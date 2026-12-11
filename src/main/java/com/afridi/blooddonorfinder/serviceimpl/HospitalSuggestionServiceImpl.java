package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.HospitalSuggestRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalSuggestionResult;
import com.afridi.blooddonorfinder.enums.Availability;
import com.afridi.blooddonorfinder.enums.ErrorCode;
import com.afridi.blooddonorfinder.exceptions.BusinessRuleException;
import com.afridi.blooddonorfinder.exceptions.ResourceNotFoundException;
import com.afridi.blooddonorfinder.mapper.HospitalSuggestionMapper;
import com.afridi.blooddonorfinder.model.DonorProfile;
import com.afridi.blooddonorfinder.repository.DonorProfileRepository;
import com.afridi.blooddonorfinder.repository.HospitalRepository;
import com.afridi.blooddonorfinder.repository.projection.HospitalSuggestionProjection;
import com.afridi.blooddonorfinder.service.HospitalSuggestionService;
import com.afridi.blooddonorfinder.util.DonorEligibility;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HospitalSuggestionServiceImpl implements HospitalSuggestionService {

    private static final List<Integer> RADIUS_STEPS_KM = List.of(3, 5, 10, 20, 40);
    private static final int MAX_PAGE_SIZE = 50;

    private final DonorProfileRepository donorProfileRepository;
    private final HospitalRepository hospitalRepository;
    private final HospitalSuggestionMapper hospitalSuggestionMapper;

    @Override
    public HospitalSuggestionResult suggestHospitals(UUID requesterId,
                                                     HospitalSuggestRequest request,
                                                     int page,
                                                     int size) {

        if (requesterId.equals(request.donorId())) {
            throw new BusinessRuleException(
                    ErrorCode.CANNOT_REQUEST_SELF,
                    "You cannot request yourself as a donor");
        }

        // 1. load the donor profile (its id is the same as the user id)
        DonorProfile donor = donorProfileRepository.findById(request.donorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.DONOR_PROFILE_NOT_FOUND,
                        "Donor not found"));

        if (donor.getAvailability() != Availability.AVAILABLE) {
            throw new BusinessRuleException(
                    ErrorCode.DONOR_NOT_AVAILABLE,
                    "This donor is not available right now");
        }
        if (!DonorEligibility.isEligible(donor.getLastDonationDate())) {
            LocalDate nextDate = DonorEligibility.nextEligibleDate(donor.getLastDonationDate());
            throw new BusinessRuleException(
                    ErrorCode.DONOR_IN_COOLDOWN,
                    "This donor is in the donation cooldown until " + nextDate);
        }
        if (donor.getLatitude() == null || donor.getLongitude() == null) {
            throw new BusinessRuleException(
                    ErrorCode.LOCATION_REQUIRED,
                    "This donor has no saved location");
        }
        // 2. midpoint = simple average of the two points
        double midLat = (request.latitude() + donor.getLatitude()) / 2;
        double midLng = (request.longitude() + donor.getLongitude()) / 2;

        // 3. safe paging, with no sorting (the SQL already sorts)
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize);

        // 4. widen the radius step by step
        for (int radius : RADIUS_STEPS_KM) {
            Page<HospitalSuggestionProjection> found = hospitalRepository.findSuggestedHospitals(
                    midLat, midLng,
                    request.latitude(), request.longitude(),
                    donor.getLatitude(), donor.getLongitude(),
                    (double) radius,
                    pageable
            );

            if (found.getTotalElements() > 0) {
                return new HospitalSuggestionResult(
                        hospitalSuggestionMapper.toResponsePage(found),
                        radius,
                        null
                );
            }
        }

        // 5. nothing found even at the biggest radius
        int maxRadius = RADIUS_STEPS_KM.get(RADIUS_STEPS_KM.size() - 1);
        return new HospitalSuggestionResult(
                Page.empty(pageable),
                maxRadius,
                "No hospitals found within " + maxRadius + " km"
        );
    }
}