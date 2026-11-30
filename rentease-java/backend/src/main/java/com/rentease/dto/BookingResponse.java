package com.rentease.dto;

import com.rentease.entity.BookingStatus;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long propertyId;
    private String propertyName;
    private Long tenantId;
    private String tenantName;
    private LocalDate moveInDate;
    private String notes;
    private BookingStatus status;
    private LocalDateTime createdAt;
}
