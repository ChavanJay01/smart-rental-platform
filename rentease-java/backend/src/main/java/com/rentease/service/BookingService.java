package com.rentease.service;

import com.rentease.dto.BookingRequest;
import com.rentease.dto.BookingResponse;
import com.rentease.dto.PageResponse;
import com.rentease.entity.*;
import com.rentease.exception.BadRequestException;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.BookingRepository;
import com.rentease.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationService notificationService;

    @Transactional
    public BookingResponse apply(BookingRequest request) {
        User tenant = currentUserProvider.getCurrentUser();
        if (tenant.getRole() != Role.TENANT) {
            throw new BadRequestException("Only tenants can apply for a property");
        }

        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + request.getPropertyId()));

        if (!property.isAvailable()) {
            throw new BadRequestException("This property is not currently available");
        }
        if (bookingRepository.existsByTenantIdAndPropertyIdAndStatus(tenant.getId(), property.getId(), BookingStatus.PENDING)) {
            throw new BadRequestException("You already have a pending application for this property");
        }

        Booking booking = Booking.builder().tenant(tenant).property(property).moveInDate(request.getMoveInDate())
                .notes(request.getNotes()).status(BookingStatus.PENDING).build();
        Booking saved = bookingRepository.save(booking);

        if (property.getManager() != null) {
            notificationService.notify(property.getManager(), "New rental application",
                    tenant.getName() + " applied for \"" + property.getName() + "\".");
        }
        notificationService.notify(property.getOwner(), "New rental application",
                tenant.getName() + " applied for \"" + property.getName() + "\".");

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getMyApplications(int page, int size) {
        User tenant = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return toPageResponse(bookingRepository.findByTenantId(tenant.getId(), pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getManagedApplications(int page, int size) {
        User actor = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (actor.getRole() == Role.ADMIN) {
            return toPageResponse(bookingRepository.findAll(pageable));
        }
        return toPageResponse(bookingRepository.findByProperty_OwnerIdOrProperty_ManagerId(actor.getId(), actor.getId(), pageable));
    }

    @Transactional
    public BookingResponse updateStatus(Long bookingId, BookingStatus newStatus) {
        User actor = currentUserProvider.getCurrentUser();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        boolean isTenant = booking.getTenant().getId().equals(actor.getId());
        boolean canManageProperty = actor.getRole() == Role.ADMIN
                || (booking.getProperty().getOwner().getId().equals(actor.getId()))
                || (booking.getProperty().getManager() != null && booking.getProperty().getManager().getId().equals(actor.getId()));

        if (newStatus == BookingStatus.CANCELLED) {
            if (!isTenant) throw new BadRequestException("Only the applicant can cancel their own application");
            if (booking.getStatus() != BookingStatus.PENDING) throw new BadRequestException("Only a pending application can be cancelled");
        } else if (newStatus == BookingStatus.APPROVED || newStatus == BookingStatus.REJECTED) {
            if (!canManageProperty) throw new BadRequestException("You do not manage this property");
            if (booking.getStatus() != BookingStatus.PENDING) throw new BadRequestException("Only a pending application can be approved or rejected");
        } else {
            throw new BadRequestException("Unsupported status transition: " + newStatus);
        }

        booking.setStatus(newStatus);
        Booking saved = bookingRepository.save(booking);

        String message = switch (newStatus) {
            case APPROVED -> "Your application for \"" + booking.getProperty().getName() + "\" was approved.";
            case REJECTED -> "Your application for \"" + booking.getProperty().getName() + "\" was rejected.";
            case CANCELLED -> "Application for \"" + booking.getProperty().getName() + "\" was cancelled.";
            default -> "Application status updated.";
        };
        if (newStatus != BookingStatus.CANCELLED) {
            notificationService.notify(booking.getTenant(), "Application update", message);
        }

        return toResponse(saved);
    }

    private PageResponse<BookingResponse> toPageResponse(Page<Booking> result) {
        List<BookingResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<BookingResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder().id(booking.getId()).propertyId(booking.getProperty().getId())
                .propertyName(booking.getProperty().getName()).tenantId(booking.getTenant().getId())
                .tenantName(booking.getTenant().getName()).moveInDate(booking.getMoveInDate()).notes(booking.getNotes())
                .status(booking.getStatus()).createdAt(booking.getCreatedAt()).build();
    }
}
