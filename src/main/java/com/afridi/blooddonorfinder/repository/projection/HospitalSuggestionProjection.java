package com.afridi.blooddonorfinder.repository.projection;

public interface HospitalSuggestionProjection {
    Long getHospitalId();
    String getName();
    String getAddress();
    String getCity();
    Double getLatitude();
    Double getLongitude();
    Double getRequesterDistanceKm();
    Double getDonorDistanceKm();
}
