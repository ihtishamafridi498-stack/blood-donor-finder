package com.afridi.blooddonorfinder.repository;

import com.afridi.blooddonorfinder.model.Hospital;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
