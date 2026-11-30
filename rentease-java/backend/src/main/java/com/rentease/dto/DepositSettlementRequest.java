package com.rentease.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class DepositSettlementRequest {
    @NotNull
    private BigDecimal deductions;
    private String reason;
}
