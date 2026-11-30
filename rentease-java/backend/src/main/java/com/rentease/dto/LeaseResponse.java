package com.rentease.dto;

import com.rentease.entity.LeaseStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LeaseResponse {
    private Long id;
    private Long propertyId;
    private String propertyName;
    private Long tenantId;
    private String tenantName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private String terms;
    private LeaseStatus status;
    private BigDecimal depositDeductions;
    private BigDecimal depositRefundAmount;
    private LocalDate depositRefundDate;
    private LocalDateTime createdAt;
}
