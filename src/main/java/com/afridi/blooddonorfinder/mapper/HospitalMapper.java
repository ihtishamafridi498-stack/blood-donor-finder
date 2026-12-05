package com.afridi.blooddonorfinder.mapper;

import com.afridi.blooddonorfinder.dtos.request.HospitalCreateRequest;
import com.afridi.blooddonorfinder.dtos.request.HospitalUpdateRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalResponse;
import com.afridi.blooddonorfinder.model.Hospital;
import org.springframework.stereotype.Component;

@Component
public class HospitalMapper {

    public HospitalResponse toResponse(Hospital hospital) {
        return new HospitalResponse(
                hospital.getId(),
                hospital.getName(),
                hospital.getAddress(),
                hospital.getCity(),
                hospital.getLatitude(),
                hospital.getLongitude(),
                hospital.getActive()
        );
    }

    public Hospital toEntity(HospitalCreateRequest request) {
        Hospital hospital = new Hospital();
        hospital.setName(request.name());
        hospital.setAddress(request.address());
        hospital.setCity(request.city());
        hospital.setLatitude(request.latitude());
        hospital.setLongitude(request.longitude());
        return hospital;
    }

    public void updateEntity(Hospital hospital, HospitalUpdateRequest request) {
        hospital.setName(request.name());
        hospital.setAddress(request.address());
        hospital.setCity(request.city());
        hospital.setLatitude(request.latitude());
        hospital.setLongitude(request.longitude());
        hospital.setActive(request.active());
    }
}
