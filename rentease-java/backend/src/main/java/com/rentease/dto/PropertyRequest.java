package com.rentease.dto;

import com.rentease.entity.PropertyType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class PropertyRequest {
    @NotBlank
    private String name;
    private String description;
    @NotNull
    private PropertyType propertyType;
    @NotBlank
    private String address;
    @NotBlank
    private String city;
    @NotBlank
    private String state;
    private String pincode;
    @NotNull @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal monthlyRent;
    @NotNull @DecimalMin(value = "0.0")
    private BigDecimal securityDeposit;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String amenities;
    private String furnishing;
    private boolean parking;
    private Long managerId;
}
