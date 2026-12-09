package com.afridi.blooddonorfinder.dtos.response;

import com.afridi.blooddonorfinder.enums.BloodGroup;

import java.util.UUID;

public record DonorSearchResponse(

        UUID donorId,

        String name,

        BloodGroup bloodGroup,

        String city,

        Double approximateDistanceKm,

        Boolean exactMatch
) {
}
