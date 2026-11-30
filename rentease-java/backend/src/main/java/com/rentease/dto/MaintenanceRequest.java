package com.rentease.dto;

import com.rentease.entity.MaintenancePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class MaintenanceRequest {
    @NotNull
    private Long propertyId;
    @NotBlank
    private String title;
    private String category;
    @NotBlank
    private String description;
    private MaintenancePriority priority;
}
