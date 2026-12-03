package com.afridi.blooddonorfinder.util;

import java.time.LocalDate;

public final class DonorEligibility {

    public static final int COOLDOWN_MONTHS = 3;

    private DonorEligibility() {
    }

    public static boolean isEligible(LocalDate lastDonationDate) {
        if (lastDonationDate == null) {
            return true;
        }
        LocalDate eligibleFrom = lastDonationDate.plusMonths(COOLDOWN_MONTHS);
        return !LocalDate.now().isBefore(eligibleFrom);
    }

    public static LocalDate nextEligibleDate(LocalDate lastDonationDate) {
        if (isEligible(lastDonationDate)) {
            return null;
        }
        return lastDonationDate.plusMonths(COOLDOWN_MONTHS);
    }
}