package com.rentease.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MaintenanceCommentResponse {
    private Long id;
    private Long authorId;
    private String authorName;
    private String authorRole;
    private String message;
    private LocalDateTime createdAt;
}
