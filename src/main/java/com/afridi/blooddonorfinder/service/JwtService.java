package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.security.CustomUserDetails;

import java.util.UUID;

public interface JwtService {

    String generateToken(CustomUserDetails userDetails);

    UUID extractUserId(String token);

    boolean validateToken(String token, CustomUserDetails userDetails);

    long getExpirationSeconds();
}