package com.afridi.blooddonorfinder.mapper;

import com.afridi.blooddonorfinder.dtos.response.DonorSearchResponse;
import com.afridi.blooddonorfinder.enums.BloodGroup;
import com.afridi.blooddonorfinder.repository.projection.DonorSearchProjection;
import org.springframework.stereotype.Component;

@Component
public class DonorSearchMapper {

    public DonorSearchResponse toResponse(DonorSearchProjection row, BloodGroup requestedGroup) {
        BloodGroup donorGroup = BloodGroup.valueOf(row.getBloodGroup());

        return new DonorSearchResponse(
                row.getDonorId(),
                row.getName(),
                donorGroup,
                row.getCity(),
                roundToOneDecimal(row.getDistanceKm()),
                donorGroup == requestedGroup
        );
    }

    private double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}