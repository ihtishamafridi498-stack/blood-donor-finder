package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.request.DonorSearchRequest;
import com.afridi.blooddonorfinder.dtos.response.DonorSearchResponse;
import com.afridi.blooddonorfinder.security.CustomUserDetails;   // use your real package
import com.afridi.blooddonorfinder.service.DonorSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
public class DonorSearchController {

    private final DonorSearchService donorSearchService;

    @GetMapping("/search")
    public ResponseEntity<Page<DonorSearchResponse>> searchDonors(
            @Valid @ModelAttribute @ParameterObject DonorSearchRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(donorSearchService.searchDonors(request, userDetails.getId()));
    }
}