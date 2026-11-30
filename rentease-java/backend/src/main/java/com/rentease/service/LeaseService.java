package com.rentease.service;

import com.rentease.dto.DepositSettlementRequest;
import com.rentease.dto.LeaseRequest;
import com.rentease.dto.LeaseResponse;
import com.rentease.dto.PageResponse;
import com.rentease.entity.*;
import com.rentease.exception.BadRequestException;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.BookingRepository;
import com.rentease.repository.LeaseRepository;
import com.rentease.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaseService {

    private final LeaseRepository leaseRepository;
    private final BookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PropertyAccessGuard accessGuard;
    private final NotificationService notificationService;

    @Transactional
    public LeaseResponse createFromApprovedBooking(LeaseRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + request.getBookingId()));

        accessGuard.assertCanManage(actor, booking.getProperty());

        if (booking.getStatus() != BookingStatus.APPROVED) {
            throw new BadRequestException("A lease can only be created from an approved application");
        }
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("Lease end date must be after the start date");
        }

        Property property = booking.getProperty();
        Lease lease = Lease.builder()
                .tenant(booking.getTenant()).property(property).booking(booking)
                .startDate(request.getStartDate()).endDate(request.getEndDate())
                .monthlyRent(property.getMonthlyRent()).securityDeposit(property.getSecurityDeposit())
                .terms(request.getTerms()).status(LeaseStatus.ACTIVE).build();

        Lease saved = leaseRepository.save(lease);

        property.setAvailable(false);
        propertyRepository.save(property);

        notificationService.notify(booking.getTenant(), "Lease created",
                "Your lease for \"" + property.getName() + "\" is now active.");

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<LeaseResponse> getMyLeases(int page, int size) {
        User tenant = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return toPageResponse(leaseRepository.findByTenantId(tenant.getId(), pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<LeaseResponse> getManagedLeases(int page, int size) {
        User actor = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (actor.getRole() == Role.ADMIN) {
            return toPageResponse(leaseRepository.findAll(pageable));
        }
        return toPageResponse(leaseRepository.findByProperty_OwnerIdOrProperty_ManagerId(actor.getId(), actor.getId(), pageable));
    }

    @Transactional(readOnly = true)
    public LeaseResponse getById(Long id) {
        User actor = currentUserProvider.getCurrentUser();
        Lease lease = findOrThrow(id);
        assertCanView(actor, lease);
        return toResponse(lease);
    }

    @Transactional
    public LeaseResponse terminate(Long id) {
        User actor = currentUserProvider.getCurrentUser();
        Lease lease = findOrThrow(id);
        accessGuard.assertCanManage(actor, lease.getProperty());

        if (lease.getStatus() != LeaseStatus.ACTIVE) {
            throw new BadRequestException("Only an active lease can be terminated");
        }
        lease.setStatus(LeaseStatus.TERMINATED);
        Lease saved = leaseRepository.save(lease);

        lease.getProperty().setAvailable(true);
        propertyRepository.save(lease.getProperty());

        notificationService.notify(lease.getTenant(), "Lease terminated",
                "Your lease for \"" + lease.getProperty().getName() + "\" has been terminated.");
        return toResponse(saved);
    }

    @Transactional
    public LeaseResponse renew(Long id, LocalDate newEndDate) {
        User actor = currentUserProvider.getCurrentUser();
        Lease lease = findOrThrow(id);
        accessGuard.assertCanManage(actor, lease.getProperty());

        if (lease.getStatus() != LeaseStatus.ACTIVE) {
            throw new BadRequestException("Only an active lease can be renewed");
        }
        if (!newEndDate.isAfter(lease.getEndDate())) {
            throw new BadRequestException("The new end date must be after the current end date");
        }
        lease.setEndDate(newEndDate);
        notificationService.notify(lease.getTenant(), "Lease renewed",
                "Your lease for \"" + lease.getProperty().getName() + "\" has been renewed until " + newEndDate + ".");
        return toResponse(leaseRepository.save(lease));
    }

    @Transactional
    public LeaseResponse settleDeposit(Long id, DepositSettlementRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        Lease lease = findOrThrow(id);
        accessGuard.assertCanManage(actor, lease.getProperty());

        if (lease.getStatus() != LeaseStatus.TERMINATED && lease.getStatus() != LeaseStatus.EXPIRED) {
            throw new BadRequestException("Deposit can only be settled after the lease has ended");
        }
        if (request.getDeductions().compareTo(lease.getSecurityDeposit()) > 0) {
            throw new BadRequestException("Deductions cannot exceed the security deposit amount");
        }

        BigDecimal refund = lease.getSecurityDeposit().subtract(request.getDeductions());
        lease.setDepositDeductions(request.getDeductions());
        lease.setDepositRefundAmount(refund);
        lease.setDepositRefundDate(LocalDate.now());

        notificationService.notify(lease.getTenant(), "Deposit settled",
                "Your security deposit for \"" + lease.getProperty().getName() + "\" has been settled. Refund: Rs. " + refund);

        return toResponse(leaseRepository.save(lease));
    }

    /** Marks any active lease past its end date as EXPIRED and frees up the property. Called on-demand from an admin endpoint. */
    @Transactional
    public int expireOverdueLeases() {
        List<Lease> overdue = leaseRepository.findByStatusAndEndDateBefore(LeaseStatus.ACTIVE, LocalDate.now());
        for (Lease lease : overdue) {
            lease.setStatus(LeaseStatus.EXPIRED);
            leaseRepository.save(lease);
            lease.getProperty().setAvailable(true);
            propertyRepository.save(lease.getProperty());
            notificationService.notify(lease.getTenant(), "Lease expired",
                    "Your lease for \"" + lease.getProperty().getName() + "\" has expired.");
        }
        return overdue.size();
    }

    private void assertCanView(User actor, Lease lease) {
        if (actor.getRole() == Role.ADMIN) return;
        if (lease.getTenant().getId().equals(actor.getId())) return;
        accessGuard.assertCanManage(actor, lease.getProperty());
    }

    private Lease findOrThrow(Long id) {
        return leaseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Lease not found with id: " + id));
    }

    private PageResponse<LeaseResponse> toPageResponse(Page<Lease> result) {
        List<LeaseResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<LeaseResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    private LeaseResponse toResponse(Lease lease) {
        return LeaseResponse.builder().id(lease.getId()).propertyId(lease.getProperty().getId())
                .propertyName(lease.getProperty().getName()).tenantId(lease.getTenant().getId())
                .tenantName(lease.getTenant().getName()).startDate(lease.getStartDate()).endDate(lease.getEndDate())
                .monthlyRent(lease.getMonthlyRent()).securityDeposit(lease.getSecurityDeposit()).terms(lease.getTerms())
                .status(lease.getStatus()).depositDeductions(lease.getDepositDeductions())
                .depositRefundAmount(lease.getDepositRefundAmount()).depositRefundDate(lease.getDepositRefundDate())
                .createdAt(lease.getCreatedAt()).build();
    }
}
