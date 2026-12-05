package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.HospitalCreateRequest;
import com.afridi.blooddonorfinder.dtos.request.HospitalUpdateRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalResponse;
import com.afridi.blooddonorfinder.enums.ErrorCode;
import com.afridi.blooddonorfinder.exceptions.ConflictException;
import com.afridi.blooddonorfinder.exceptions.ResourceNotFoundException;
import com.afridi.blooddonorfinder.mapper.HospitalMapper;
import com.afridi.blooddonorfinder.model.Hospital;
import com.afridi.blooddonorfinder.repository.HospitalRepository;
import com.afridi.blooddonorfinder.service.HospitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HospitalServiceImpl implements HospitalService {

    private final HospitalRepository hospitalRepository;
    private final HospitalMapper hospitalMapper;

    private Hospital findHospitalOrThrow(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.HOSPITAL_NOT_FOUND,
                        "hospital not found with id: " + id
                ));
    }

    private Pageable buildPageable(int page, int size) {

        if (page < 0) {
            page = 0;
        }
        if (size < 1) {
            size = 1;
        }
        if (size > 50) {
            size = 50;
        }

        Sort sort = Sort.by(Sort.Direction.ASC, "name");
        return PageRequest.of(page, size, sort);
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }

    @Override
    public Page<HospitalResponse> getActiveHospitals(String city, int page, int size) {

        Pageable pageable = buildPageable(page, size);
        Page<Hospital> hospitals;

        if (city == null || city.isBlank()) {
            hospitals = hospitalRepository.findByActiveTrue(pageable);
        } else {
            hospitals = hospitalRepository
                    .findByActiveTrueAndCityIgnoreCase(city.trim(), pageable);
        }

        return hospitals.map(hospitalMapper::toResponse);
    }

    @Override
    public HospitalResponse getHospitalById(Long id) {
        Hospital hospital = findHospitalOrThrow(id);
        return hospitalMapper.toResponse(hospital);
    }

    @Override
    public Page<HospitalResponse> getAllHospitals(int page, int size) {
        Pageable pageable = buildPageable(page, size);

        Page<Hospital> hospitals = hospitalRepository.findAll(pageable);

        return hospitals.map(hospitalMapper::toResponse);
    }

    @Override
    @Transactional
    public HospitalResponse createHospital(HospitalCreateRequest request) {
        String name = normalize(request.name());
        String city = normalize(request.city());
        String address = normalize(request.address());

        if (hospitalRepository.existsByNameIgnoreCaseAndCityIgnoreCase(name, city)) {
            throw new ConflictException(
                    ErrorCode.HOSPITAL_ALREADY_EXISTS,
                    "hospital already exists in this city"
            );
        }
        Hospital hospital = hospitalMapper.toEntity(request);

        hospital.setName(name);
        hospital.setCity(city);
        hospital.setAddress(address);

        Hospital savedHospital = hospitalRepository.save(hospital);
        return hospitalMapper.toResponse(savedHospital);
    }

    @Override
    @Transactional
    public HospitalResponse updateHospital(Long id, HospitalUpdateRequest request) {
        Hospital hospital = findHospitalOrThrow(id);

        String name = normalize(request.name());
        String city = normalize(request.city());
        String address = normalize(request.address());

        if (hospitalRepository.existsByNameIgnoreCaseAndCityIgnoreCaseAndIdNot(name, city, id)) {
            throw new ConflictException(
                    ErrorCode.HOSPITAL_ALREADY_EXISTS,
                    "hospital already exists with this name in this city"
            );
        }

        hospitalMapper.updateEntity(hospital, request);
        hospital.setName(name);
        hospital.setCity(city);
        hospital.setAddress(address);

        Hospital savedHospital = hospitalRepository.save(hospital);
        return hospitalMapper.toResponse(savedHospital);
    }

    @Override
    @Transactional
    public void deleteHospital(Long id) {
        Hospital hospital = findHospitalOrThrow(id);

        if (Boolean.FALSE.equals(hospital.getActive())) {
            return;
        }

        hospital.setActive(false);

        hospitalRepository.save(hospital);

    }
}
