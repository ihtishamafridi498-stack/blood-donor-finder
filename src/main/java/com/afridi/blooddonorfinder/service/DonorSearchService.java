package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.DonorSearchRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorSearchResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface DonorSearchService {
    Page<DonorSearchResponse> searchDonors(DonorSearchRequest request, UUID id);
}
