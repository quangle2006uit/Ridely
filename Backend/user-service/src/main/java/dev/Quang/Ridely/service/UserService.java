package dev.Quang.Ridely.service;

import dev.Quang.Ridely.dto.request.RegisterRequest;
import dev.Quang.Ridely.dto.response.UserResponse;
import dev.Quang.Ridely.entity.Role;
import dev.Quang.Ridely.entity.User;
import dev.Quang.Ridely.exception.AppException;
import dev.Quang.Ridely.exception.ErrorCode;
import dev.Quang.Ridely.repository.RoleRepository;
import dev.Quang.Ridely.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final String DEFAULT_ROLE = "CUSTOMER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = blankToNull(request.getEmail());
        if (email != null) {
            email = email.toLowerCase(Locale.ROOT);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USERNAME_EXISTED);
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new AppException(ErrorCode.PHONE_NUMBER_EXISTED);
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        // Role luôn do server gán, không nhận từ client
        Role role = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Missing role " + DEFAULT_ROLE));

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .email(email)
                .address(blankToNull(request.getAddress()))
                .role(role)
                .build();
        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new AppException(ErrorCode.DATA_CONFLICT);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
