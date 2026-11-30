package com.rentease.controller;

import com.rentease.dto.DepositSettlementRequest;
import com.rentease.dto.LeaseRequest;
import com.rentease.dto.LeaseResponse;
import com.rentease.dto.PageResponse;
import com.rentease.service.LeaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/leases")
@RequiredArgsConstructor
public class LeaseController {

    private final LeaseService leaseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<LeaseResponse> create(@Valid @RequestBody LeaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaseService.createFromApprovedBooking(request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PageResponse<LeaseResponse>> myLeases(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(leaseService.getMyLeases(page, size));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<PageResponse<LeaseResponse>> managedLeases(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(leaseService.getManagedLeases(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaseResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.getById(id));
    }

    @PutMapping("/{id}/terminate")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<LeaseResponse> terminate(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.terminate(id));
    }

    @PutMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<LeaseResponse> renew(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        String newEndDateStr = body.get("newEndDate");
        if (newEndDateStr == null) throw new com.rentease.exception.BadRequestException("Request body must include 'newEndDate'");
        return ResponseEntity.ok(leaseService.renew(id, LocalDate.parse(newEndDateStr)));
    }

    @PutMapping("/{id}/settle-deposit")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<LeaseResponse> settleDeposit(@PathVariable Long id, @Valid @RequestBody DepositSettlementRequest request) {
        return ResponseEntity.ok(leaseService.settleDeposit(id, request));
    }

    @PostMapping("/expire-overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<java.util.Map<String, Integer>> expireOverdue() {
        return ResponseEntity.ok(java.util.Map.of("expiredCount", leaseService.expireOverdueLeases()));
    }
}
