package com.afridi.blooddonorfinder.dtos.request;

import com.afridi.blooddonorfinder.enums.BloodGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateDonorProfileRequest(
        @NotNull(message = "Blood group is required")
        BloodGroup bloodGroup,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must be at most 100 characters")
        String city,

        @PastOrPresent(message = "Last donation date cannot be in the future")
        LocalDate lastDonationDate
) {
}
