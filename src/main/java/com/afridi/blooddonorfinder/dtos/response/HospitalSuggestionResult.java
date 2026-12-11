package com.afridi.blooddonorfinder.dtos.response;

import org.springframework.data.domain.Page;

public record HospitalSuggestionResult(
        Page<HospitalSuggestionResponse> hospitals,

        Integer searchRadiusKm,

        String message

) {
}
