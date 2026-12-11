package com.afridi.blooddonorfinder.repository;

import com.afridi.blooddonorfinder.model.Hospital;
import com.afridi.blooddonorfinder.repository.projection.HospitalSuggestionProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HospitalRepository extends JpaRepository<Hospital,Long> {

    Page<Hospital> findByActiveTrue(Pageable pageable);

    Page<Hospital> findByActiveTrueAndCityIgnoreCase(
            String city,
            Pageable pageable
    );

    boolean existsByNameIgnoreCaseAndCityIgnoreCase(String name, String city);

    boolean existsByNameIgnoreCaseAndCityIgnoreCaseAndIdNot(
            String name,
            String city,
            Long id
    );
    @Query(
            nativeQuery = true,
            value = """
        SELECT t.id            AS "hospitalId",
               t.name          AS "name",
               t.address       AS "address",
               t.city          AS "city",
               t.latitude      AS "latitude",
               t.longitude     AS "longitude",
               t.requester_km  AS "requesterDistanceKm",
               t.donor_km      AS "donorDistanceKm"
        FROM (
            SELECT h.id, h.name, h.address, h.city, h.latitude, h.longitude,

                   6371 * acos(LEAST(1, GREATEST(-1,
                         cos(radians(:midLat)) * cos(radians(h.latitude))
                       * cos(radians(h.longitude) - radians(:midLng))
                       + sin(radians(:midLat)) * sin(radians(h.latitude))))) AS mid_km,

                   6371 * acos(LEAST(1, GREATEST(-1,
                         cos(radians(:reqLat)) * cos(radians(h.latitude))
                       * cos(radians(h.longitude) - radians(:reqLng))
                       + sin(radians(:reqLat)) * sin(radians(h.latitude))))) AS requester_km,

                   6371 * acos(LEAST(1, GREATEST(-1,
                         cos(radians(:donorLat)) * cos(radians(h.latitude))
                       * cos(radians(h.longitude) - radians(:donorLng))
                       + sin(radians(:donorLat)) * sin(radians(h.latitude))))) AS donor_km

            FROM hospitals h
            WHERE h.is_active = true
              AND h.latitude  BETWEEN :midLat - (:radiusKm / 111.0)
                                  AND :midLat + (:radiusKm / 111.0)
              AND h.longitude BETWEEN :midLng - (:radiusKm / (111.0 * cos(radians(:midLat))))
                                  AND :midLng + (:radiusKm / (111.0 * cos(radians(:midLat))))
        ) t
        WHERE t.mid_km <= :radiusKm
        ORDER BY GREATEST(t.requester_km, t.donor_km) ASC,
                 (t.requester_km + t.donor_km) ASC,
                 t.id ASC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM (
            SELECT 6371 * acos(LEAST(1, GREATEST(-1,
                         cos(radians(:midLat)) * cos(radians(h.latitude))
                       * cos(radians(h.longitude) - radians(:midLng))
                       + sin(radians(:midLat)) * sin(radians(h.latitude))))) AS mid_km
            FROM hospitals h
            WHERE h.is_active = true
              AND h.latitude  BETWEEN :midLat - (:radiusKm / 111.0)
                                  AND :midLat + (:radiusKm / 111.0)
              AND h.longitude BETWEEN :midLng - (:radiusKm / (111.0 * cos(radians(:midLat))))
                                  AND :midLng + (:radiusKm / (111.0 * cos(radians(:midLat))))
        ) t
        WHERE t.mid_km <= :radiusKm
        """
    )
    Page<HospitalSuggestionProjection> findSuggestedHospitals(
            @Param("midLat") Double midLat,
            @Param("midLng") Double midLng,
            @Param("reqLat") Double reqLat,
            @Param("reqLng") Double reqLng,
            @Param("donorLat") Double donorLat,
            @Param("donorLng") Double donorLng,
            @Param("radiusKm") Double radiusKm,
            Pageable pageable
    );
}
