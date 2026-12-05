package com.afridi.blooddonorfinder.dtos.response;

public record HospitalResponse(
        Long id,
        String name,
        String address,
        String city,
        Double latitude,
        Double longitude,
        boolean active
) {
}
