package com.afridi.blooddonorfinder.dtos.response;

public record HospitalSuggestionResponse(

        Long hospitalId,

        String name,

        String address,

        String city,

        Double latitude,

        Double longitude,

        Double requesterDistanceKm,

        Double donorDistanceKm
) {
}
