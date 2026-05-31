package edu.cit.hontiveros.cebs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String tokenType;
    private String accessToken;
    private String refreshToken;
    private long accessTokenExpiresInMs;
    private long refreshTokenExpiresInMs;
    private UserResponse user;

    public static AuthResponse of(
            String accessToken,
            String refreshToken,
            long accessTokenExpiresInMs,
            long refreshTokenExpiresInMs,
            UserResponse user
    ) {
        return AuthResponse.builder()
                .tokenType("Bearer")
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiresInMs(accessTokenExpiresInMs)
                .refreshTokenExpiresInMs(refreshTokenExpiresInMs)
                .user(user)
                .build();
    }
}