package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.HospitalCreateRequest;
import com.afridi.blooddonorfinder.dtos.request.HospitalUpdateRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalResponse;
import org.springframework.data.domain.Page;

public interface HospitalService {
    Page<HospitalResponse> getActiveHospitals(String city, int page, int size);

    HospitalResponse getHospitalById(Long id);

    Page<HospitalResponse> getAllHospitals(int page, int size);

    HospitalResponse createHospital(HospitalCreateRequest request);

    HospitalResponse updateHospital(Long id,HospitalUpdateRequest request);

    void deleteHospital(Long id);
}
