package com.afridi.blooddonorfinder.security;

import com.afridi.blooddonorfinder.model.User;
import com.afridi.blooddonorfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        String value = identifier.trim();

        Optional<User> user = value.contains("@")
                ? userRepository.findByEmail(value.toLowerCase())
                : userRepository.findByPhone(value);

        return new CustomUserDetails(
                user.orElseThrow(() -> new UsernameNotFoundException("User not found")));
    }

    public CustomUserDetails loadUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new CustomUserDetails(user);
    }
}