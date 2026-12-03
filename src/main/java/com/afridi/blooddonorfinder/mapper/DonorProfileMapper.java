package com.afridi.blooddonorfinder.mapper;

import com.afridi.blooddonorfinder.dtos.response.DonorAvailabilityResponse;
import com.afridi.blooddonorfinder.dtos.response.DonorProfileResponse;
import com.afridi.blooddonorfinder.model.DonorProfile;
import com.afridi.blooddonorfinder.util.DonorEligibility;
import org.springframework.stereotype.Component;



@Component
public class DonorProfileMapper {

    public DonorProfileResponse toResponse(DonorProfile donorProfile){
       return new DonorProfileResponse(
               donorProfile.getBloodGroup(),
               donorProfile.getCity(),
               donorProfile.getLastDonationDate(),
               donorProfile.getAvailability(),
               donorProfile.getLatitude(),
               donorProfile.getLongitude(),
               donorProfile.getLocationUpdatedAt(),
               DonorEligibility.isEligible(donorProfile.getLastDonationDate()),
               DonorEligibility.nextEligibleDate(donorProfile.getLastDonationDate()),
               donorProfile.getCreatedAt(),
               donorProfile.getUpdatedAt()
       );
    }

    public DonorAvailabilityResponse toAvailabilityResponse(DonorProfile donorProfile) {
        return new DonorAvailabilityResponse(
                donorProfile.getAvailability(),
                DonorEligibility.isEligible(donorProfile.getLastDonationDate()),
                DonorEligibility.nextEligibleDate(donorProfile.getLastDonationDate())
        );
    }
}
