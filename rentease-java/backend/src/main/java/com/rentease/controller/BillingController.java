package com.rentease.controller;

import com.rentease.dto.BillRequest;
import com.rentease.dto.BillResponse;
import com.rentease.dto.PageResponse;
import com.rentease.dto.PaymentResponse;
import com.rentease.entity.BillStatus;
import com.rentease.service.BillingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @PostMapping("/api/bills")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<BillResponse> createBill(@Valid @RequestBody BillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billingService.createBill(request));
    }

    @GetMapping("/api/bills/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PageResponse<BillResponse>> myBills(
            @RequestParam(required = false) BillStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(billingService.getMyBills(status, page, size));
    }

    @GetMapping("/api/bills")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<PageResponse<BillResponse>> managedBills(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(billingService.getManagedBills(page, size));
    }

    @GetMapping("/api/bills/{id}")
    public ResponseEntity<BillResponse> getBillById(@PathVariable Long id) {
        return ResponseEntity.ok(billingService.getBillById(id));
    }

    @PostMapping("/api/payments/{billId}/pay")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PaymentResponse> payBill(@PathVariable Long billId) {
        return ResponseEntity.ok(billingService.payBill(billId));
    }

    @GetMapping("/api/payments/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PageResponse<PaymentResponse>> myPayments(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(billingService.getMyPayments(page, size));
    }
}
