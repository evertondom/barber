package com.barbearia;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {
    record Dados(String nome, BigDecimal preco) {}

    private final ServicoRepository servicos;
    private final Autenticacao auth;

    public ServicoController(ServicoRepository servicos, Autenticacao auth) {
        this.servicos = servicos;
        this.auth = auth;
    }

    @GetMapping
    List<Servico> listar() { return servicos.findAllByOrderByNome(); }

    @PostMapping
    Servico criar(@RequestHeader(value = "Authorization", required = false) String h, @RequestBody Dados d) {
        auth.admin(h);
        if (d.nome() == null || d.nome().isBlank() || d.preco() == null || d.preco().signum() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe nome e um preço válido");
        Servico s = new Servico();
        s.nome = d.nome().trim();
        s.preco = d.preco();
        return servicos.save(s);
    }

    @PutMapping("/{id}")
    Servico editar(@RequestHeader(value = "Authorization", required = false) String h, @PathVariable Long id, @RequestBody Dados d) {
        auth.admin(h);
        Servico s = servicos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
        if (d.nome() != null && !d.nome().isBlank()) s.nome = d.nome().trim();
        if (d.preco() != null && d.preco().signum() >= 0) s.preco = d.preco();
        return servicos.save(s);
    }

    @DeleteMapping("/{id}")
    void remover(@RequestHeader(value = "Authorization", required = false) String h, @PathVariable Long id) {
        auth.admin(h);
        servicos.deleteById(id);
    }
}
