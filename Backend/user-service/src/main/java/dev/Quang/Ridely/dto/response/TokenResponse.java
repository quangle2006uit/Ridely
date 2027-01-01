package dev.Quang.Ridely.dto.response;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TokenResponse {
    String accessToken;
    String refreshToken;
}
