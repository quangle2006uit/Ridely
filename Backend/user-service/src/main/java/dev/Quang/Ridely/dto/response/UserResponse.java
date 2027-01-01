package dev.Quang.Ridely.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import dev.Quang.Ridely.entity.User;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(Long id, String username, String phoneNumber, String email,
                           String address, String role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getPhoneNumber(), user.getEmail(),
                user.getAddress(), user.getRole().getName(), user.getCreatedAt());
    }
}
