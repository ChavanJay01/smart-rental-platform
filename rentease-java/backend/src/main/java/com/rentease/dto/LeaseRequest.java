package com.rentease.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter @Setter
public class LeaseRequest {
    @NotNull
    private Long bookingId;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    private String terms;
}
