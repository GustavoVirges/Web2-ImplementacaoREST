package org.example.dto;

import org.example.model.Perfil;
import org.example.model.Usuario;

// A senha nunca é devolvida no JSON
public record UsuarioResponse(Long id, String login, Perfil perfil) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getLogin(), u.getPerfil());
    }
}
