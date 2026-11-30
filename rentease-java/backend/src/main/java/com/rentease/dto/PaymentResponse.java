package com.rentease.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private Long billId;
    private String billType;
    private BigDecimal amount;
    private String transactionId;
    private String status;
    private LocalDateTime createdAt;
}
