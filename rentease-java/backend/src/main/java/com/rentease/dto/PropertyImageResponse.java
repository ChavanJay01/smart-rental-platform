package com.rentease.dto;

import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PropertyImageResponse {
    private Long id;
    private String url;
    private boolean primary;
    private int sortOrder;
}
