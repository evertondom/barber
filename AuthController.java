package com.barbearia;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Registro(String nome, String login, String senha) {}
    record Credenciais(String login, String senha) {}
    record Sessao(String token, String nome, boolean admin) {}

    private final UsuarioRepository repo;
    private final String adminLogin;
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder();

    public AuthController(UsuarioRepository repo, @Value("${barbearia.admin-login}") String adminLogin) {
        this.repo = repo;
        this.adminLogin = adminLogin;
    }

    @PostMapping("/registrar")
    Sessao registrar(@RequestBody Registro r) {
        if (vazio(r.nome()) || vazio(r.login()) || vazio(r.senha()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preencha nome, login e senha");
        if (repo.findByLogin(r.login().trim()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse login já existe");
        Usuario u = new Usuario();
        u.nome = r.nome().trim();
        u.login = r.login().trim();
        u.senhaHash = enc.encode(r.senha());
        return abrirSessao(u);
    }

    @PostMapping("/login")
    Sessao login(@RequestBody Credenciais c) {
        Usuario u = repo.findByLogin(c.login() == null ? "" : c.login().trim())
            .filter(x -> c.senha() != null && enc.matches(c.senha(), x.senhaHash))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos"));
        return abrirSessao(u);
    }

    private Sessao abrirSessao(Usuario u) {
        u.admin = u.login.equals(adminLogin);
        u.token = UUID.randomUUID().toString();
        repo.save(u);
        return new Sessao(u.token, u.nome, u.admin);
    }

    private boolean vazio(String s) { return s == null || s.isBlank(); }
}
