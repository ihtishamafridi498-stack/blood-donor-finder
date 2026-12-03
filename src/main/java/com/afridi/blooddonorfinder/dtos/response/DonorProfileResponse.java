package com.afridi.blooddonorfinder.dtos.response;

import com.afridi.blooddonorfinder.enums.Availability;
import com.afridi.blooddonorfinder.enums.BloodGroup;

import java.time.Instant;
import java.time.LocalDate;


public record DonorProfileResponse(
        BloodGroup bloodGroup,
        String city,
        LocalDate lastDonationDate,
        Availability availability,
        Double latitude,
        Double longitude,
        Instant locationUpdatedAt,
        boolean eligibleToDonate,
        LocalDate nextEligibleDate,
        Instant createdAt,
        Instant updatedAt
) {
}
