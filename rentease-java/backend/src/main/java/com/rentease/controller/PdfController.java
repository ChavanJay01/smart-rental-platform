package com.rentease.controller;

import com.rentease.entity.User;
import com.rentease.service.CurrentUserProvider;
import com.rentease.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Streams generated PDFs directly rather than saving them to disk: leases and receipts
 * are cheap to regenerate on demand from the current DB state, and this way there's no
 * stale-file problem if a lease is later renewed or a bill's late fee changes.
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class PdfController {

    private final PdfService pdfService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/leases/{id}")
    public ResponseEntity<byte[]> downloadLease(@PathVariable Long id) {
        User actor = currentUserProvider.getCurrentUser();
        byte[] pdf = pdfService.generateLeaseAgreement(id, actor);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=lease-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/payments/{id}/receipt")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long id) {
        User actor = currentUserProvider.getCurrentUser();
        byte[] pdf = pdfService.generatePaymentReceipt(id, actor);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=receipt-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
