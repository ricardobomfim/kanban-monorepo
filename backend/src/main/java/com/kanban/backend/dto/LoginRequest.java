package com.kanban.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de autenticação")
public record LoginRequest(
        @Schema(description = "E-mail cadastrado", example = "ricardo@kanban.dev")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Informe um e-mail válido")
        String email,

        @Schema(description = "Senha de acesso", example = "Senha@123")
        @NotBlank(message = "A senha é obrigatória")
        String senha
) {
}
