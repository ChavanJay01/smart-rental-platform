package com.rentease.dto;

import com.rentease.entity.PropertyType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PropertyResponse {
    private Long id;
    private String name;
    private String description;
    private PropertyType propertyType;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private BigDecimal monthlyRent;
    private BigDecimal securityDeposit;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String amenities;
    private String furnishing;
    private boolean parking;
    private boolean available;
    private Long ownerId;
    private String ownerName;
    private Long managerId;
    private String managerName;
    private List<PropertyImageResponse> images;
    private LocalDateTime createdAt;
}
