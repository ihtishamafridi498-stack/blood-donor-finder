package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.LoginRequest;
import com.afridi.blooddonorfinder.dtos.request.RegisterRequest;
import com.afridi.blooddonorfinder.dtos.response.AuthResponse;
import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;


public interface AuthService {
    UserProfileResponse registerUser(RegisterRequest registerRequest);

    AuthResponse loginUser( LoginRequest loginRequest);
}
