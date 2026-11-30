package com.rentease.dto;

import com.rentease.entity.BillStatus;
import com.rentease.entity.BillType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BillResponse {
    private Long id;
    private Long leaseId;
    private Long tenantId;
    private String tenantName;
    private Long propertyId;
    private String propertyName;
    private BillType billType;
    private BigDecimal amount;
    private BigDecimal discount;
    private BigDecimal lateFee;
    private BigDecimal totalAmount;
    private LocalDate dueDate;
    private String period;
    private BillStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private Long paymentId;
}
