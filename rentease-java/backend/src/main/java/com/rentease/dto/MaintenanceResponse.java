package com.rentease.dto;

import com.rentease.entity.MaintenancePriority;
import com.rentease.entity.MaintenanceStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MaintenanceResponse {
    private Long id;
    private Long propertyId;
    private String propertyName;
    private Long tenantId;
    private String tenantName;
    private String title;
    private String category;
    private String description;
    private MaintenancePriority priority;
    private MaintenanceStatus status;
    private Long assignedToId;
    private String assignedToName;
    private LocalDateTime dueAt;
    private boolean overdue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
