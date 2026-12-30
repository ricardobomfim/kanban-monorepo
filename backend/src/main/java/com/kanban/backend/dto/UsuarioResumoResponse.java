package com.kanban.backend.dto;

import com.kanban.backend.model.Usuario;

public record UsuarioResumoResponse(
        Long id,
        String nome,
        String email
) {
    public static UsuarioResumoResponse fromEntity(Usuario usuario) {
        return new UsuarioResumoResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
