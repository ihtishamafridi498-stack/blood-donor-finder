package com.afridi.blooddonorfinder.repository.projection;

import java.util.UUID;

public interface DonorSearchProjection {
    UUID getDonorId();
    String getName();
    String getBloodGroup();
    String getCity();
    Double getDistanceKm();
}