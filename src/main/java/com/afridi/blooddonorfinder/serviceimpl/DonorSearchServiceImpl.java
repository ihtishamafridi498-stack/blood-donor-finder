package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.DonorSearchRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorSearchResponse;
import com.afridi.blooddonorfinder.enums.BloodGroup;
import com.afridi.blooddonorfinder.enums.Availability;   // change to your enum name
import com.afridi.blooddonorfinder.enums.UserStatus;         // change to your enum name
import com.afridi.blooddonorfinder.mapper.DonorSearchMapper;
import com.afridi.blooddonorfinder.repository.DonorProfileRepository;
import com.afridi.blooddonorfinder.repository.projection.DonorSearchProjection;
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
public class DonorSearchServiceImpl implements com.afridi.blooddonorfinder.service.DonorSearchService {

    private static final double KM_PER_DEGREE = 111.0;
    private static final int COOLDOWN_MONTHS = 3;

    private final DonorProfileRepository donorProfileRepository;
    private final DonorSearchMapper donorSearchMapper;

    @Transactional(readOnly = true)
    public Page<DonorSearchResponse> searchDonors(DonorSearchRequest request, UUID requesterId) {

        // Step 1: which donor blood groups are allowed?
        List<String> bloodGroups = getAllowedBloodGroups(request);

        // Step 2: donors who donated after this date are still in cooldown
        LocalDate cooldownCutoff = LocalDate.now().minusMonths(COOLDOWN_MONTHS);

        // Step 3: the bounding box (a square around the requester)
        double latitudeChange = request.maxDistanceKm() / KM_PER_DEGREE;
        double longitudeChange = request.maxDistanceKm()
                / (KM_PER_DEGREE * Math.cos(Math.toRadians(request.latitude())));

        double minLat = request.latitude() - latitudeChange;
        double maxLat = request.latitude() + latitudeChange;
        double minLon = request.longitude() - longitudeChange;
        double maxLon = request.longitude() + longitudeChange;

        // Step 5: page and size only. NO sort, because the SQL already sorts.
        Pageable pageable = PageRequest.of(request.page(), request.size());

        // Step 6: call the database
        Page<DonorSearchProjection> results = donorProfileRepository.searchDonors(
                request.latitude(),
                request.longitude(),
                request.maxDistanceKm(),
                bloodGroups,
                Availability.AVAILABLE.name(),
                UserStatus.ACTIVE.name(),
                cooldownCutoff,
                requesterId,
                minLat, maxLat,
                minLon, maxLon,
                pageable
        );

        // Step 7: convert each database row to a safe response object
        return results.map(row -> donorSearchMapper.toResponse(row, request.bloodGroup()));
    }

    private List<String> getAllowedBloodGroups(DonorSearchRequest request) {
        List<BloodGroup> groups = request.includeCompatible()
                ? request.bloodGroup().getCompatibleDonorGroups()
                : List.of(request.bloodGroup());

        return groups.stream().map(Enum::name).toList();
    }

}