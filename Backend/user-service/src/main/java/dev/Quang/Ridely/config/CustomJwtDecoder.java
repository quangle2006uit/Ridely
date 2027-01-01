package dev.Quang.Ridely.config;

import dev.Quang.Ridely.exception.AppException;
import dev.Quang.Ridely.exception.ErrorCode;
import dev.Quang.Ridely.repository.AccessTokenRecallRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.time.Duration;

// Kiểm tra chữ ký, hạn và trạng thái thu hồi của token trong mỗi request
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomJwtDecoder implements JwtDecoder {
    NimbusJwtDecoder nimbusJwtDecoder;
    AccessTokenRecallRepository accessTokenRecallRepository;

    public CustomJwtDecoder(
            @Value("${ldq.jwt.base64-secret}") String jwtKey,
            AccessTokenRecallRepository accessTokenRecallRepository) {
        this.accessTokenRecallRepository = accessTokenRecallRepository;
        this.nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(SecurityConfiguration.getSecretKey(jwtKey))
                .macAlgorithm(SecurityConfiguration.JWT_ALGORITHM)
                .build();
        this.nimbusJwtDecoder.setJwtValidator(new JwtTimestampValidator(Duration.ZERO));
    }

    @Override
    public Jwt decode(String token) {
        Jwt jwt = nimbusJwtDecoder.decode(token);
        if (accessTokenRecallRepository.existsByJti(jwt.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return jwt;
    }
}
