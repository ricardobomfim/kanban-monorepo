package com.kanban.backend.dto;

public record AuthResponse(
        String token,
        String tipo,
        long expiresIn,
        UsuarioResumoResponse usuario
) {
    public static AuthResponse bearer(String token, long expiresIn, UsuarioResumoResponse usuario) {
        return new AuthResponse(token, "Bearer", expiresIn, usuario);
    }
}
