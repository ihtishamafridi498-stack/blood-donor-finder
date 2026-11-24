package com.afridi.blooddonorfinder.serviceimpl;

import com.afridi.blooddonorfinder.dtos.request.LoginRequest;
import com.afridi.blooddonorfinder.dtos.request.RegisterRequest;
import com.afridi.blooddonorfinder.dtos.response.AuthResponse;
import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;
import com.afridi.blooddonorfinder.enums.ErrorCode;
import com.afridi.blooddonorfinder.enums.Role;
import com.afridi.blooddonorfinder.enums.UserStatus;
import com.afridi.blooddonorfinder.exceptions.AuthenticationFailedException;
import com.afridi.blooddonorfinder.exceptions.ConflictException;
import com.afridi.blooddonorfinder.exceptions.ForbiddenOperationException;
import com.afridi.blooddonorfinder.mapper.UserMapper;
import com.afridi.blooddonorfinder.model.User;
import com.afridi.blooddonorfinder.repository.UserRepository;
import com.afridi.blooddonorfinder.security.CustomUserDetails;
import com.afridi.blooddonorfinder.service.AuthService;
import com.afridi.blooddonorfinder.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public UserProfileResponse registerUser(RegisterRequest registerRequest) {


        String name = registerRequest.name().trim();
        String email = normalizeEmail(registerRequest.email());
        String phone = normalizePhone(registerRequest.phone());

        if (email != null && userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    ErrorCode.EMAIL_ALREADY_EXISTS,
                    "Email already exists"
            );
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new ConflictException(
                    ErrorCode.PHONE_ALREADY_EXISTS,
                    "phone number already exists"
            );
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(registerRequest.password()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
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

    @Override
    public AuthResponse loginUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.identifier().trim(),
                            loginRequest.password()));

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails);

            return AuthResponse.bearer(token, jwtService.getExpirationSeconds());

        } catch (DisabledException e) {
            throw new ForbiddenOperationException(
                    ErrorCode.ACCOUNT_BLOCKED, "Your account is blocked");
        } catch (AuthenticationException e) {
            throw new AuthenticationFailedException(
                    ErrorCode.INVALID_CREDENTIALS, "Invalid email/phone or password");
        }
    }
}
