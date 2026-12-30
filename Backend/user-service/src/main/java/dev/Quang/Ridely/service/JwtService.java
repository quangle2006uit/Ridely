package dev.Quang.Ridely.service;

import dev.Quang.Ridely.config.CustomJwtEncoder;
import dev.Quang.Ridely.dto.request.LoginRequest;
import dev.Quang.Ridely.entity.User;
import dev.Quang.Ridely.exception.AppException;
import dev.Quang.Ridely.exception.ErrorCode;
import dev.Quang.Ridely.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.time.Instant;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JwtService {
    PasswordEncoder passwordEncoder;
    CustomJwtEncoder customJwtEncoder;
    UserRepository userRepository;

    @NonFinal
    @Value("${ldq.jwt.time-token-expire}")
    long tokenExpireSeconds;


    @Transactional(readOnly = true)
    public String login (LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(tokenExpireSeconds))
                .claim("role", user.getRole().getName())
                .build();

        return customJwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }


}
