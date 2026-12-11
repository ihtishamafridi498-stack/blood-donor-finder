package com.afridi.blooddonorfinder.mapper;

import com.afridi.blooddonorfinder.dtos.response.HospitalSuggestionResponse;
import com.afridi.blooddonorfinder.repository.projection.HospitalSuggestionProjection;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class HospitalSuggestionMapper {

    public HospitalSuggestionResponse toResponse(HospitalSuggestionProjection p) {
        return new HospitalSuggestionResponse(
                p.getHospitalId(),
                p.getName(),
                p.getAddress(),
                p.getCity(),
                p.getLatitude(),
                p.getLongitude(),
                roundToHalfKm(p.getRequesterDistanceKm()),
                roundToHalfKm(p.getDonorDistanceKm())
        );
    }

    public Page<HospitalSuggestionResponse> toResponsePage(Page<HospitalSuggestionProjection> page) {
        return page.map(this::toResponse);
    }

    private double roundToHalfKm(double km) {
        return Math.round(km * 2) / 2.0;
    }
}
