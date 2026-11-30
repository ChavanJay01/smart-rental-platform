package com.rentease.dto;

import com.rentease.entity.BillType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
public class BillRequest {
    @NotNull
    private Long leaseId;
    @NotNull
    private BillType billType;
    @NotNull @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;
    @NotNull
    private LocalDate dueDate;
    @NotBlank
    private String period;
    private BigDecimal discount;
}
