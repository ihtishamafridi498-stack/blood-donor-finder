package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.HospitalSuggestRequest;
import com.afridi.blooddonorfinder.dtos.response.HospitalSuggestionResult;

import java.util.UUID;

public interface HospitalSuggestionService {

    HospitalSuggestionResult suggestHospitals(UUID requesterId,
                                              HospitalSuggestRequest request,
                                              int page,
                                              int size);
}