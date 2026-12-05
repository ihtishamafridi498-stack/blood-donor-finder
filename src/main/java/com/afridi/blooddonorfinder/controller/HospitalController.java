package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.response.HospitalResponse;
import com.afridi.blooddonorfinder.service.HospitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
public class HospitalController {

    private final HospitalService hospitalService;

    @GetMapping
    public ResponseEntity<Page<HospitalResponse>> getActiveHospitals(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                hospitalService.getActiveHospitals(city, page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalResponse> getHospitalById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                hospitalService.getHospitalById(id)
        );
    }

}
