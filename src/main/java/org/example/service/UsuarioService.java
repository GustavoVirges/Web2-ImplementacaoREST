package org.example.service;

import org.example.dao.UsuarioDao;
import org.example.dto.UsuarioRequest;
import org.example.dto.UsuarioResponse;
import org.example.exception.ConflitoException;
import org.example.exception.RecursoNaoEncontradoException;
import org.example.model.Perfil;
import org.example.model.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private static final Long NENHUM_ID = -1L;

    private final UsuarioDao usuarioDao;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioDao usuarioDao, PasswordEncoder passwordEncoder) {
        this.usuarioDao = usuarioDao;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse insert(UsuarioRequest req) {
        String login = req.login().trim();
        validarLoginUnico(login, NENHUM_ID);
        Usuario usuario = new Usuario();
        aplicar(usuario, req, login);
        return UsuarioResponse.de(usuarioDao.insert(usuario));
    }

    public UsuarioResponse update(Long id, UsuarioRequest req) {
        Usuario usuario = obter(id);
        String login = req.login().trim();
        validarLoginUnico(login, id);
        aplicar(usuario, req, login);
        return UsuarioResponse.de(usuarioDao.update(usuario));
    }

    public void delete(Long id) {
        usuarioDao.delete(obter(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse selectById(Long id) {
        return UsuarioResponse.de(obter(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> selectAll() {
        return usuarioDao.findAll().stream().map(UsuarioResponse::de).toList();
    }

    /** Chamado ao iniciar a aplicação: garante um ADMIN para conseguir entrar no sistema. */
    public void criarAdminSeNaoExistir(String login, String senha) {
        if (usuarioDao.findByLogin(login).isEmpty()) {
            insert(new UsuarioRequest(login, senha, Perfil.ADMIN));
        }
    }

    private Usuario obter(Long id) {
        Validacoes.validarId(id);
        return usuarioDao.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário " + id + " não encontrado"));
    }

    private void validarLoginUnico(String login, Long ignorarId) {
        if (usuarioDao.existsByLogin(login, ignorarId)) {
            throw new ConflitoException("Já existe um usuário com o login '" + login + "'");
        }
    }

    private void aplicar(Usuario u, UsuarioRequest req, String login) {
        u.setLogin(login);
        u.setSenha(passwordEncoder.encode(req.senha()));
        u.setPerfil(req.perfil());
    }
}
