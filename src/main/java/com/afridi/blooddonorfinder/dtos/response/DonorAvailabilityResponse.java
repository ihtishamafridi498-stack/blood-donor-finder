package com.afridi.blooddonorfinder.dtos.response;

import com.afridi.blooddonorfinder.enums.Availability;

import java.time.LocalDate;

public record DonorAvailabilityResponse(
        Availability availability,
        boolean eligibleToDonate,
        LocalDate nextEligibleDate
) {}