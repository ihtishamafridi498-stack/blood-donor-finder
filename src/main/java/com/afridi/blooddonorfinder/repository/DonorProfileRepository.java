package com.afridi.blooddonorfinder.repository;

import com.afridi.blooddonorfinder.model.DonorProfile;
import com.afridi.blooddonorfinder.repository.projection.DonorSearchProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DonorProfileRepository extends JpaRepository<DonorProfile, UUID> {

    @Query(value = """
        SELECT * FROM (
            SELECT dp.user_id AS "donorId",
                   u.name AS "name",
                   dp.blood_group AS "bloodGroup",
                   dp.city AS "city",
                   6371 * 2 * ASIN(SQRT(LEAST(1.0,
                       POWER(SIN(RADIANS(dp.latitude - :latitude) / 2), 2)
                       + COS(RADIANS(:latitude)) * COS(RADIANS(dp.latitude))
                       * POWER(SIN(RADIANS(dp.longitude - :longitude) / 2), 2)
                   ))) AS "distanceKm"
            FROM donor_profiles dp
            JOIN users u ON u.id = dp.user_id
            WHERE dp.availability = :availableStatus
              AND u.status = :activeStatus
              AND dp.blood_group IN (:bloodGroups)
              AND (dp.last_donation_date IS NULL OR dp.last_donation_date <= :cooldownCutoff)
              AND dp.user_id <> :requesterId
              AND dp.latitude BETWEEN :minLat AND :maxLat
              AND dp.longitude BETWEEN :minLon AND :maxLon
        ) AS results
        WHERE results."distanceKm" <= :maxDistanceKm
        ORDER BY results."distanceKm" ASC, results."donorId" ASC
        """,
            countQuery = """
        SELECT COUNT(*) FROM (
            SELECT 6371 * 2 * ASIN(SQRT(LEAST(1.0,
                       POWER(SIN(RADIANS(dp.latitude - :latitude) / 2), 2)
                       + COS(RADIANS(:latitude)) * COS(RADIANS(dp.latitude))
                       * POWER(SIN(RADIANS(dp.longitude - :longitude) / 2), 2)
                   ))) AS "distanceKm"
            FROM donor_profiles dp
            JOIN users u ON u.id = dp.user_id
            WHERE dp.availability = :availableStatus
              AND u.status = :activeStatus
              AND dp.blood_group IN (:bloodGroups)
              AND (dp.last_donation_date IS NULL OR dp.last_donation_date <= :cooldownCutoff)
              AND dp.user_id <> :requesterId
              AND dp.latitude BETWEEN :minLat AND :maxLat
              AND dp.longitude BETWEEN :minLon AND :maxLon
        ) AS results
        WHERE results."distanceKm" <= :maxDistanceKm
        """,
            nativeQuery = true)
    Page<DonorSearchProjection> searchDonors(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("maxDistanceKm") double maxDistanceKm,
            @Param("bloodGroups") List<String> bloodGroups,
            @Param("availableStatus") String availableStatus,
            @Param("activeStatus") String activeStatus,
            @Param("cooldownCutoff") LocalDate cooldownCutoff,
            @Param("requesterId") UUID requesterId,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            Pageable pageable);
}