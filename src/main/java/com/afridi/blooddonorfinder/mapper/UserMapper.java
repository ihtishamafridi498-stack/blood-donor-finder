package com.afridi.blooddonorfinder.mapper;

import com.afridi.blooddonorfinder.dtos.response.UserProfileResponse;
import com.afridi.blooddonorfinder.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileResponse toResponse(User user){
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
