package dev.Quang.Ridely.config;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.time.Duration;

// Kiểm tra chữ ký và hạn của token trong mỗi request
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomJwtDecoder implements JwtDecoder {
    NimbusJwtDecoder nimbusJwtDecoder;

    public CustomJwtDecoder(
            @Value("${ldq.jwt.base64-secret}") String jwtKey) {
        this.nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(SecurityConfiguration.getSecretKey(jwtKey))
                .macAlgorithm(SecurityConfiguration.JWT_ALGORITHM)
                .build();
        this.nimbusJwtDecoder.setJwtValidator(new JwtTimestampValidator(Duration.ZERO));
    }

    @Override
    public Jwt decode(String token) {
        return nimbusJwtDecoder.decode(token);
    }
}
