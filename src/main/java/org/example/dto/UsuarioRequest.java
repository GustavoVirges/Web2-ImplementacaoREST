package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.model.Perfil;

public record UsuarioRequest(
        @NotBlank(message = "é obrigatório")
        @Size(min = 3, max = 40, message = "deve ter entre 3 e 40 caracteres")
        String login,

        @NotBlank(message = "é obrigatório")
        @Size(min = 6, max = 60, message = "deve ter entre 6 e 60 caracteres")
        String senha,

        @NotNull(message = "é obrigatório (ADMIN ou USUARIO)")
        Perfil perfil) {
}
