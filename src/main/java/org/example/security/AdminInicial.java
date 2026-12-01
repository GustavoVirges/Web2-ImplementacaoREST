package org.example.security;

import org.example.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro ADMIN quando a aplicação sobe.
 * Sem ele ninguém conseguiria entrar, já que cadastrar usuário exige estar logado como ADMIN.
 * Login e senha ficam no application.properties (app.admin.*).
 */
@Component
public class AdminInicial implements CommandLineRunner {

    private final UsuarioService usuarioService;
    private final String login;
    private final String senha;

    public AdminInicial(UsuarioService usuarioService,
                        @Value("${app.admin.login}") String login,
                        @Value("${app.admin.senha}") String senha) {
        this.usuarioService = usuarioService;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        usuarioService.criarAdminSeNaoExistir(login, senha);
    }
}
