package com.barbearia;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Autenticacao {
    private final UsuarioRepository usuarios;

    public Autenticacao(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    public Usuario logado(String h) {
        if (h == null || !h.startsWith("Bearer "))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login");
        return usuarios.findByToken(h.substring(7))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão expirada"));
    }

    public Usuario admin(String h) {
        Usuario u = logado(h);
        if (!Boolean.TRUE.equals(u.admin))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Só o dono pode fazer isso");
        return u;
    }
}
