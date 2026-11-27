package com.afridi.blooddonorfinder.service;

import com.afridi.blooddonorfinder.dtos.request.ChangePasswordRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateProfileRequest;
import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;


import java.util.UUID;

public interface UserService {

    UserProfileResponse getProfile(UUID userId);

    UserProfileResponse updateProfile(UUID id,  UpdateProfileRequest request);

    void changePassword(UUID id, ChangePasswordRequest request);

}
