package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.request.HospitalCreateRequest;
import com.afridi.blooddonorfinder.dtos.request.HospitalUpdateRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalResponse;
import com.afridi.blooddonorfinder.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/hospitals")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminHospitalController {

    private final HospitalService hospitalService;

    @GetMapping
    public ResponseEntity<Page<HospitalResponse>> getAllHospitals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                hospitalService.getAllHospitals(page, size)
        );
    }

    @PostMapping
    public ResponseEntity<HospitalResponse> createHospital(
            @Valid @RequestBody HospitalCreateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hospitalService.createHospital(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HospitalResponse> updateHospital(
            @PathVariable Long id,
            @Valid @RequestBody HospitalUpdateRequest request) {

        return ResponseEntity.ok(
                hospitalService.updateHospital(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospital(
            @PathVariable Long id) {

        hospitalService.deleteHospital(id);

        return ResponseEntity.noContent().build();
    }
}
