package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.request.HospitalSuggestRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalSuggestionResult;
import com.afridi.blooddonorfinder.security.CustomUserDetails;
import com.afridi.blooddonorfinder.service.HospitalSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
@Tag(name = "Hospital Suggestions")
public class HospitalSuggestionController {

    private final HospitalSuggestionService hospitalSuggestionService;

    @GetMapping("/suggest")
    @Operation(summary = "Suggest hospitals between the requester and a chosen donor")
    public ResponseEntity<HospitalSuggestionResult> suggest(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute HospitalSuggestRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        HospitalSuggestionResult result = hospitalSuggestionService.suggestHospitals(
                userDetails.getId(),
                request,
                page,
                size
        );
        return ResponseEntity.ok(result);
    }
}
