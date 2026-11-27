package com.afridi.blooddonorfinder.controller;

import com.afridi.blooddonorfinder.dtos.request.ChangePasswordRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateProfileRequest;
import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;
import com.afridi.blooddonorfinder.security.CustomUserDetails;
import com.afridi.blooddonorfinder.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails){
       return ResponseEntity.ok(
               userService.getProfile(userDetails.getId())
       );
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(userDetails.getId(), request));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest passwordRequest)
    {
        userService.changePassword(userDetails.getId(),passwordRequest);
        return ResponseEntity
                .noContent()
                .build();
    }
}
