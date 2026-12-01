package org.example.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dao.UsuarioDao;
import org.example.dto.ErroResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.util.List;

/**
 * Camada de segurança (requisito g).
 * Autenticação: HTTP Basic (login e senha enviados em toda requisição).
 * Permissão: depende do perfil do usuário (ADMIN ou USUARIO).
 */
@Configuration
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API REST sem sessão: o login vai em cada requisição.
                // O CSRF só serve para sites com sessão; ligado, ele bloquearia todo POST/PUT/DELETE.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Consultas são públicas
                        .requestMatchers(HttpMethod.GET, "/jogadores/**", "/itens/**").permitAll()
                        // Insert, update e delete de jogadores e itens: precisa estar logado com permissão
                        .requestMatchers("/jogadores/**", "/itens/**").hasAnyRole("ADMIN", "USUARIO")
                        // Gerenciar usuários: só ADMIN
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(this::naoAutenticado))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(this::naoAutenticado)
                        .accessDeniedHandler(this::semPermissao));
        return http.build();
    }

    /** Senhas são salvas com hash BCrypt. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Diz ao Spring Security como buscar o usuário no banco na hora do login. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioDao usuarioDao) {
        return login -> usuarioDao.findByLogin(login)
                .map(u -> User.withUsername(u.getLogin())
                        .password(u.getSenha())
                        .roles(u.getPerfil().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    // 401: não mandou login, ou login/senha errados
    private void naoAutenticado(HttpServletRequest req, HttpServletResponse resp,
                                AuthenticationException ex) throws IOException {
        resp.setHeader("WWW-Authenticate", "Basic realm=\"jogadores-api\"");
        escreverErro(req, resp, HttpStatus.UNAUTHORIZED, "Login necessário ou usuário/senha inválidos");
    }

    // 403: está logado, mas o perfil não tem permissão
    private void semPermissao(HttpServletRequest req, HttpServletResponse resp,
                              AccessDeniedException ex) throws IOException {
        escreverErro(req, resp, HttpStatus.FORBIDDEN, "Seu perfil não tem permissão para este serviço");
    }

    // Devolve o erro no mesmo formato JSON dos outros erros da API
    private void escreverErro(HttpServletRequest req, HttpServletResponse resp,
                              HttpStatus status, String mensagem) throws IOException {
        resp.setStatus(status.value());
        resp.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(resp.getOutputStream(),
                ErroResponse.de(status, mensagem, req.getRequestURI(), List.of()));
    }
}
