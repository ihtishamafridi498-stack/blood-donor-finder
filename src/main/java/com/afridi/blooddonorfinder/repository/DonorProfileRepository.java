package com.afridi.blooddonorfinder.repository;

import com.afridi.blooddonorfinder.model.DonorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface DonorProfileRepository extends JpaRepository<DonorProfile, UUID> {
}
