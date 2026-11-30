package com.rentease.service;

import com.rentease.dto.*;
import com.rentease.entity.*;
import com.rentease.exception.BadRequestException;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.BillRepository;
import com.rentease.repository.LeaseRepository;
import com.rentease.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;
    private final LeaseRepository leaseRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PropertyAccessGuard accessGuard;
    private final NotificationService notificationService;

    @Value("${app.late-fee.grace-period-days}")
    private int gracePeriodDays;

    @Value("${app.late-fee.fixed-fee}")
    private BigDecimal fixedFee;

    @Value("${app.late-fee.percentage-fee}")
    private BigDecimal percentageFee;

    @Value("${app.late-fee.max-fee}")
    private BigDecimal maxFee;

    @Transactional
    public BillResponse createBill(BillRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        Lease lease = leaseRepository.findById(request.getLeaseId())
                .orElseThrow(() -> new ResourceNotFoundException("Lease not found with id: " + request.getLeaseId()));
        accessGuard.assertCanManage(actor, lease.getProperty());

        if (lease.getStatus() != LeaseStatus.ACTIVE) {
            throw new BadRequestException("Bills can only be created for an active lease");
        }

        Bill bill = Bill.builder()
                .lease(lease).tenant(lease.getTenant()).property(lease.getProperty())
                .billType(request.getBillType()).amount(request.getAmount())
                .discount(request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO)
                .dueDate(request.getDueDate()).period(request.getPeriod())
                .status(BillStatus.UNPAID).build();

        Bill saved = billRepository.save(bill);
        notificationService.notify(lease.getTenant(), "New bill",
                "A new " + request.getBillType() + " bill of Rs. " + request.getAmount() + " is due on " + request.getDueDate() + ".");

        return toResponse(saved);
    }

    // Not readOnly: this may write via applyLateFeeIfOverdue() below. A readOnly transaction
    // sets the underlying JDBC connection to read-only against PostgreSQL, which would reject
    // that write with a real SQL error the moment a bill becomes newly overdue during a read.
    @Transactional
    public PageResponse<BillResponse> getMyBills(BillStatus status, int page, int size) {
        User tenant = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").descending());
        Page<Bill> result = billRepository.findByTenantId(tenant.getId(), pageable);
        // Recompute overdue status/late fee lazily on read so it's always current without a scheduler.
        result.getContent().forEach(this::applyLateFeeIfOverdue);
        List<BillResponse> content = status == null
                ? result.getContent().stream().map(this::toResponse).collect(Collectors.toList())
                : result.getContent().stream().filter(b -> b.getStatus() == status).map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<BillResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    @Transactional
    public PageResponse<BillResponse> getManagedBills(int page, int size) {
        User actor = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").descending());
        Page<Bill> result = actor.getRole() == Role.ADMIN
                ? billRepository.findAll(pageable)
                : billRepository.findByProperty_OwnerIdOrProperty_ManagerId(actor.getId(), actor.getId(), pageable);
        result.getContent().forEach(this::applyLateFeeIfOverdue);
        List<BillResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<BillResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    /** Applies the configured grace period / fixed+percentage late fee (capped) to an unpaid overdue bill. */
    private void applyLateFeeIfOverdue(Bill bill) {
        if (bill.getStatus() != BillStatus.UNPAID) return;
        LocalDate graceEnd = bill.getDueDate().plusDays(gracePeriodDays);
        if (LocalDate.now().isAfter(graceEnd)) {
            BigDecimal percentagePart = bill.getAmount().multiply(percentageFee).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal computedFee = fixedFee.add(percentagePart).min(maxFee);
            bill.setLateFee(computedFee);
            bill.setStatus(BillStatus.OVERDUE);
            billRepository.save(bill);
        }
    }

    @Transactional
    public PaymentResponse payBill(Long billId) {
        User tenant = currentUserProvider.getCurrentUser();
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + billId));

        if (!bill.getTenant().getId().equals(tenant.getId())) {
            throw new BadRequestException("You can only pay your own bills");
        }
        if (bill.getStatus() == BillStatus.PAID) {
            throw new BadRequestException("This bill has already been paid");
        }
        if (paymentRepository.existsByBillId(billId)) {
            throw new BadRequestException("A payment for this bill already exists");
        }

        applyLateFeeIfOverdue(bill);

        // Simulated local payment gateway - always succeeds for a well-formed request, per the
        // spec's explicit instruction not to require a real payment gateway for this project.
        Payment payment = Payment.builder()
                .bill(bill).tenant(tenant).amount(bill.getTotalAmount())
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .status("SUCCESS").build();
        Payment savedPayment = paymentRepository.save(payment);

        bill.setStatus(BillStatus.PAID);
        bill.setPaidAt(java.time.LocalDateTime.now());
        billRepository.save(bill);

        notificationService.notify(tenant, "Payment successful",
                "Your payment of Rs. " + payment.getAmount() + " for " + bill.getBillType() + " was successful. Transaction ID: " + payment.getTransactionId());

        return toPaymentResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> getMyPayments(int page, int size) {
        User tenant = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Payment> result = paymentRepository.findByTenantId(tenant.getId(), pageable);
        List<PaymentResponse> content = result.getContent().stream().map(this::toPaymentResponse).collect(Collectors.toList());
        return PageResponse.<PaymentResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    @Transactional
    public BillResponse getBillById(Long id) {
        User actor = currentUserProvider.getCurrentUser();
        Bill bill = billRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Bill not found with id: " + id));
        if (actor.getRole() != Role.ADMIN && !bill.getTenant().getId().equals(actor.getId())) {
            accessGuard.assertCanManage(actor, bill.getProperty());
        }
        applyLateFeeIfOverdue(bill);
        return toResponse(bill);
    }

    public BigDecimal getTotalCollectedRevenue() {
        return billRepository.sumCollectedRevenue();
    }

    private BillResponse toResponse(Bill bill) {
        Long paymentId = bill.getStatus() == BillStatus.PAID
                ? paymentRepository.findByBillId(bill.getId()).map(Payment::getId).orElse(null)
                : null;
        return BillResponse.builder().id(bill.getId()).leaseId(bill.getLease().getId())
                .tenantId(bill.getTenant().getId()).tenantName(bill.getTenant().getName())
                .propertyId(bill.getProperty().getId()).propertyName(bill.getProperty().getName())
                .billType(bill.getBillType()).amount(bill.getAmount()).discount(bill.getDiscount())
                .lateFee(bill.getLateFee()).totalAmount(bill.getTotalAmount()).dueDate(bill.getDueDate())
                .period(bill.getPeriod()).status(bill.getStatus()).paidAt(bill.getPaidAt())
                .createdAt(bill.getCreatedAt()).paymentId(paymentId).build();
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder().id(payment.getId()).billId(payment.getBill().getId())
                .billType(payment.getBill().getBillType().name()).amount(payment.getAmount())
                .transactionId(payment.getTransactionId()).status(payment.getStatus())
                .createdAt(payment.getCreatedAt()).build();
    }
}
