package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.ChangePasswordRequest;
import com.afridi.blooddonorfinder.dtos.request.UpdateProfileRequest;
import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;
import com.afridi.blooddonorfinder.enums.ErrorCode;
import com.afridi.blooddonorfinder.exceptions.BusinessRuleException;
import com.afridi.blooddonorfinder.exceptions.ConflictException;
import com.afridi.blooddonorfinder.exceptions.ResourceNotFoundException;
import com.afridi.blooddonorfinder.mapper.UserMapper;
import com.afridi.blooddonorfinder.model.User;
import com.afridi.blooddonorfinder.repository.UserRepository;
import com.afridi.blooddonorfinder.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + userId
                ));

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(UUID id, UpdateProfileRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + id
                ));
        String name = normalizeName(request.name());
        String email = normalizeEmail(request.email());
        String phone = normalizePhone(request.phone());

        String finalEmail = (email != null) ? email : user.getEmail();
        String finalPhone = (phone != null) ? phone : user.getPhone();


        if (finalEmail == null && finalPhone == null) {
            throw new BusinessRuleException(
                    ErrorCode.CONTACT_REQUIRED,
                    "Either email or phone is required"
            );
        }

        if (finalEmail != null && !finalEmail.equals(user.getEmail())
                && userRepository.existsByEmailAndIdNot(finalEmail, id)) {
            throw new ConflictException(
                    ErrorCode.EMAIL_ALREADY_EXISTS,
                    "Email is already in use"
            );
        }

        if (finalPhone != null && !finalPhone.equals(user.getPhone())
                && userRepository.existsByPhoneAndIdNot(finalPhone, id)) {
            throw new ConflictException(
                    ErrorCode.PHONE_ALREADY_EXISTS,
                    "Phone is already in use"
            );
        }

        user.setName(name);
        user.setEmail(finalEmail);
        user.setPhone(finalPhone);

        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);

    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return name.trim();
    }

    @Override
    @Transactional
    public void changePassword(UUID id, ChangePasswordRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + id
                ));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException(
                    ErrorCode.INVALID_CURRENT_PASSWORD,
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException(
                    ErrorCode.PASSWORD_UNCHANGED,
                    "New password must be different from the current password"
            );
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);
    }
}



