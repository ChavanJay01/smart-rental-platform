package com.rentease.controller;

import com.rentease.dto.MaintenanceRequest;
import com.rentease.dto.MaintenanceResponse;
import com.rentease.dto.MaintenanceStatusUpdateRequest;
import com.rentease.dto.PageResponse;
import com.rentease.service.MaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<MaintenanceResponse> create(@Valid @RequestBody MaintenanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenanceService.createTicket(request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<PageResponse<MaintenanceResponse>> myTickets(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(maintenanceService.getMyTickets(page, size));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<PageResponse<MaintenanceResponse>> managedTickets(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(maintenanceService.getManagedTickets(page, size));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PROPERTY_OWNER','PROPERTY_MANAGER')")
    public ResponseEntity<MaintenanceResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody MaintenanceStatusUpdateRequest request) {
        return ResponseEntity.ok(maintenanceService.updateStatus(id, request));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<java.util.List<com.rentease.dto.MaintenanceCommentResponse>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.getComments(id));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<com.rentease.dto.MaintenanceCommentResponse> addComment(
            @PathVariable Long id, @Valid @RequestBody com.rentease.dto.MaintenanceCommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenanceService.addComment(id, request));
    }
}
