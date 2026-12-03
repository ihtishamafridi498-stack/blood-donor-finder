package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.CreateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorAvailabilityRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateLocationRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorAvailabilityResponse;
import com.afridi.blooddonorfinder.dtos.response.DonorProfileResponse;



import java.util.UUID;

public interface DonorProfileService {

    DonorProfileResponse createMyDonorProfile(UUID userId, CreateDonorProfileRequest request);

    DonorProfileResponse updateMyDonorProfile(UUID id, UpdateDonorProfileRequest request);

    DonorProfileResponse getMyDonorProfile(UUID id);

    DonorAvailabilityResponse updateMyAvailability(UUID id, UpdateDonorAvailabilityRequest request);

    void updateMyLocation(UUID id, UpdateLocationRequest request);
}
