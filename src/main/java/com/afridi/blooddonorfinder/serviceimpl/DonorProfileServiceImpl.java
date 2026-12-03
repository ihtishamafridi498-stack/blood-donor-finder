package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.CreateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorAvailabilityRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateLocationRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorAvailabilityResponse;
import com.afridi.blooddonorfinder.dtos.response.DonorProfileResponse;
import com.afridi.blooddonorfinder.enums.Availability;
import com.afridi.blooddonorfinder.enums.ErrorCode;
import com.afridi.blooddonorfinder.exceptions.BusinessRuleException;
import com.afridi.blooddonorfinder.exceptions.ConflictException;
import com.afridi.blooddonorfinder.exceptions.ResourceNotFoundException;
import com.afridi.blooddonorfinder.mapper.DonorProfileMapper;
import com.afridi.blooddonorfinder.model.DonorProfile;
import com.afridi.blooddonorfinder.model.User;
import com.afridi.blooddonorfinder.repository.DonorProfileRepository;
import com.afridi.blooddonorfinder.repository.UserRepository;
import com.afridi.blooddonorfinder.service.DonorProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonorProfileServiceImpl implements DonorProfileService {

    private final DonorProfileRepository donorProfileRepository;
    private final UserRepository userRepository;
    private final DonorProfileMapper profileMapper;

    private DonorProfile findProfileOrThrow(UUID userId) {
        return donorProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.DONOR_PROFILE_NOT_FOUND,
                        "Donor profile not found."
                ));
    }

    @Override
    @Transactional
    public DonorProfileResponse createMyDonorProfile(UUID userId, CreateDonorProfileRequest request) {
        if (donorProfileRepository.existsById(userId)) {
            throw new ConflictException(
                    ErrorCode.DONOR_PROFILE_ALREADY_EXISTS,
                    "Donor profile already exists."
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found."
                ));

        DonorProfile donorProfile = new DonorProfile();
        donorProfile.setUser(user);
        donorProfile.setBloodGroup(request.bloodGroup());
        donorProfile.setCity(request.city());
        donorProfile.setLastDonationDate(request.lastDonationDate());

        DonorProfile savedDonorProfile = donorProfileRepository.save(donorProfile);
        return profileMapper.toResponse(savedDonorProfile);
    }

    @Override
    @Transactional
    public DonorProfileResponse updateMyDonorProfile(UUID userId, UpdateDonorProfileRequest request) {
        DonorProfile donorProfile = findProfileOrThrow(userId);

        donorProfile.setCity(request.city());
        donorProfile.setLastDonationDate(request.lastDonationDate());

        DonorProfile savedDonorProfile = donorProfileRepository.saveAndFlush(donorProfile);
        return profileMapper.toResponse(savedDonorProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public DonorProfileResponse getMyDonorProfile(UUID userId) {
        DonorProfile donorProfile = findProfileOrThrow(userId);
        return profileMapper.toResponse(donorProfile);
    }

    @Override
    @Transactional
    public DonorAvailabilityResponse updateMyAvailability(UUID userId, UpdateDonorAvailabilityRequest request) {
        DonorProfile donorProfile = findProfileOrThrow(userId);

        if (request.availability() == Availability.AVAILABLE
                && (donorProfile.getLatitude() == null || donorProfile.getLongitude() == null)) {
            throw new BusinessRuleException(
                    ErrorCode.LOCATION_REQUIRED,
                    "Set your location before becoming available."
            );
        }

        donorProfile.setAvailability(request.availability());

        DonorProfile savedDonorProfile = donorProfileRepository.saveAndFlush(donorProfile);
        return profileMapper.toAvailabilityResponse(savedDonorProfile);
    }

    @Override
    @Transactional
    public void updateMyLocation(UUID userId, UpdateLocationRequest request) {
        DonorProfile donorProfile = findProfileOrThrow(userId);

        donorProfile.setLatitude(request.latitude());
        donorProfile.setLongitude(request.longitude());
        donorProfile.setLocationUpdatedAt(Instant.now());

        donorProfileRepository.saveAndFlush(donorProfile);
    }
}
