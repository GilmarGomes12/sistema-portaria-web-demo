package com.ghg.Portaria.domain.usuario.dto;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        String nome,
        String perfil
) {
    public static LoginResponse of(
            String accessToken,
            String refreshToken,
            long expiresIn,
            String nome,
            String perfil) {
        return new LoginResponse(accessToken, refreshToken, "Bearer", expiresIn, nome, perfil);
    }
}

