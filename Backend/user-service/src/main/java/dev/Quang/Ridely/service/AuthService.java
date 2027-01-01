package dev.Quang.Ridely.service;

import dev.Quang.Ridely.config.CustomJwtEncoder;
import dev.Quang.Ridely.dto.request.LoginRequest;
import dev.Quang.Ridely.dto.request.RefreshRequest;
import dev.Quang.Ridely.dto.response.TokenResponse;
import dev.Quang.Ridely.entity.AccessTokenRecall;
import dev.Quang.Ridely.entity.TokenExpire;
import dev.Quang.Ridely.entity.User;
import dev.Quang.Ridely.exception.AppException;
import dev.Quang.Ridely.exception.ErrorCode;
import dev.Quang.Ridely.repository.AccessTokenRecallRepository;
import dev.Quang.Ridely.repository.TokenExpireRepository;
import dev.Quang.Ridely.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {
    PasswordEncoder passwordEncoder;
    CustomJwtEncoder customJwtEncoder;
    UserRepository userRepository;
    AccessTokenRecallRepository accessTokenRecallRepository;
    TokenExpireRepository tokenExpireRepository;


    @NonFinal
    @Value("${ldq.jwt.time-access-token-expire}")
    long tokenExpireSeconds;

    @NonFinal
    @Value("${ldq.jwt.time-refresh-token-expire}")
    long refreshTokenExpireSeconds;




    @Transactional
    public TokenResponse login (LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        return getToken(user);
    }

    @Transactional
    public TokenResponse refreshToken (RefreshRequest refreshRequest) {
        TokenExpire tokenExpire = tokenExpireRepository.findByJti(refreshRequest.getRefreshToken())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

        if(tokenExpire.getExpiredAt().isBefore(Instant.now())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        // Mỗi refresh token chỉ dùng được một lần
        tokenExpire.setExpiredAt(Instant.now());

        return getToken(tokenExpire.getUser());
    }


    @Transactional
    public void logout(Jwt token) {
        User user = userRepository.findById(Long.valueOf(token.getSubject()))
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        Instant now = Instant.now();

        tokenExpireRepository.expireAllByUserId(user.getId(), now);

        accessTokenRecallRepository.save(AccessTokenRecall.builder()
                .jti(token.getId())
                .user(user)
                .expiredAt(token.getExpiresAt())
                .build());
    }
    private TokenResponse getToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(tokenExpireSeconds))
                .claim("role", user.getRole().getName())
                .build();

        TokenExpire refreshToken = TokenExpire.builder()
                .jti(UUID.randomUUID().toString())
                .user(user)
                .expiredAt(now.plusSeconds(refreshTokenExpireSeconds))
                .build();

        tokenExpireRepository.save(refreshToken);

        return TokenResponse.builder()
                .accessToken(customJwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue())
                .refreshToken(refreshToken.getJti())
                .build();
    }
}
