package dev.Quang.Ridely.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

// Tạo token khi đăng nhập, luôn ký bằng JWT_ALGORITHM để khớp với CustomJwtDecoder
@Component
public class CustomJwtEncoder implements JwtEncoder {
    private static final JwsHeader HEADER = JwsHeader.with(SecurityConfiguration.JWT_ALGORITHM).build();

    private final JwtEncoder delegate;

    public CustomJwtEncoder(SecretKey jwtSecretKey) {
        this.delegate = new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Override
    public Jwt encode(JwtEncoderParameters parameters) {
        return delegate.encode(JwtEncoderParameters.from(HEADER, parameters.getClaims()));
    }
}
