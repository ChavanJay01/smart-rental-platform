package com.rentease.dto;

import com.rentease.entity.MaintenanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class MaintenanceStatusUpdateRequest {
    @NotNull
    private MaintenanceStatus status;
    private Long assignedToId;
    private String internalNotes;
}
