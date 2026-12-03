package com.afridi.blooddonorfinder.dtos.request;

import com.afridi.blooddonorfinder.enums.Availability;
import jakarta.validation.constraints.NotNull;

public record UpdateDonorAvailabilityRequest(
        @NotNull(message = "Availability is required")
        Availability availability
) {
}
