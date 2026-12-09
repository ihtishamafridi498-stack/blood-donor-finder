package com.afridi.blooddonorfinder.dtos.request;

import com.afridi.blooddonorfinder.enums.BloodGroup;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DonorSearchRequest(
        @NotNull(message = "Blood group is required")
        BloodGroup bloodGroup,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
        @DecimalMax(value = "90.0", message = "Latitude must not exceed 90")
        Double latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
        @DecimalMax(value = "180.0", message = "Longitude must not exceed 180")
        Double longitude,

        @Min(value = 1, message = "Maximum distance must be at least 1 km")
        @Max(value = 100, message = "Maximum distance cannot exceed 100 km")
        Integer maxDistanceKm,

        Boolean includeCompatible,

        @Min(value = 0, message = "Page must be at least 0")
        Integer page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size cannot exceed 50")
        Integer size
) {
    private static final int DEFAULT_MAX_DISTANCE_KM = 20;
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;

    public DonorSearchRequest {
        maxDistanceKm = maxDistanceKm == null ? DEFAULT_MAX_DISTANCE_KM : maxDistanceKm;
        includeCompatible = includeCompatible == null || includeCompatible;
        page = page == null ? DEFAULT_PAGE : page;
        size = size == null ? DEFAULT_SIZE : size;
    }
}