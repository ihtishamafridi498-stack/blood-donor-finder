package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.request.CreateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorAvailabilityRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateDonorProfileRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateLocationRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorAvailabilityResponse;
import com.afridi.blooddonorfinder.dtos.response.DonorProfileResponse;
import com.afridi.blooddonorfinder.security.CustomUserDetails;
import com.afridi.blooddonorfinder.service.DonorProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
public class DonorProfileController {

    private final DonorProfileService donorProfileService;

    @PostMapping("/me")
    public ResponseEntity<DonorProfileResponse> createDonorProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateDonorProfileRequest request
    )
    {
        DonorProfileResponse response = donorProfileService.createMyDonorProfile(userDetails.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    public ResponseEntity<DonorProfileResponse> updateDonorProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateDonorProfileRequest request
    )
    {
        return ResponseEntity.ok(donorProfileService.updateMyDonorProfile(userDetails.getId(),request));

    }

    @GetMapping("/me")
    public ResponseEntity<DonorProfileResponse> viewDonorProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails
    )
    {
        return ResponseEntity.ok(donorProfileService.getMyDonorProfile(userDetails.getId()));
    }

    @PatchMapping("/me/availability")
    public ResponseEntity<DonorAvailabilityResponse> updateDonorAvailability(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateDonorAvailabilityRequest request
    )
    {
       return ResponseEntity.ok(donorProfileService.updateMyAvailability(userDetails.getId(),request));
    }

    @PutMapping("/me/location")
    public ResponseEntity<Void> updateLocation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateLocationRequest request
    )
    {
        donorProfileService.updateMyLocation(userDetails.getId(),request);
        return ResponseEntity
                .noContent()
                .build();
    }
}
