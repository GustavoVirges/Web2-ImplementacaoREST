package org.example.dao;

import org.example.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioDao {
    Usuario insert(Usuario usuario);
    Usuario update(Usuario usuario);
    void delete(Usuario usuario);
    Optional<Usuario> findById(Long id);
    List<Usuario> findAll();

    /** Usado no login. */
    Optional<Usuario> findByLogin(String login);

    /** Existe outro usuário (id diferente de ignorarId) com esse login? */
    boolean existsByLogin(String login, Long ignorarId);
}
