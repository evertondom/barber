package com.barbearia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {
    record Novo(Long servicoId, LocalDateTime dataHora) {}
    record Item(Long id, String servico, BigDecimal preco, LocalDateTime dataHora) {}

    private final AgendamentoRepository agendamentos;
    private final ServicoRepository servicos;
    private final Autenticacao auth;

    public AgendamentoController(AgendamentoRepository a, ServicoRepository s, Autenticacao auth) {
        this.agendamentos = a;
        this.servicos = s;
        this.auth = auth;
    }

    // Horários já ocupados em um dia (público): /api/agendamentos/ocupados?data=2026-12-18
    @GetMapping("/ocupados")
    List<LocalDateTime> ocupados(@RequestParam LocalDate data) {
        return agendamentos
            .findByDataHoraGreaterThanEqualAndDataHoraLessThan(data.atStartOfDay(), data.plusDays(1).atStartOfDay())
            .stream().map(a -> a.dataHora).toList();
    }

    @PostMapping
    Item criar(@RequestHeader(value = "Authorization", required = false) String h, @RequestBody Novo n) {
        Usuario u = auth.logado(h);
        if (n.servicoId() == null || n.dataHora() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe serviço e horário");
        Servico s = servicos.findById(n.servicoId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Serviço não existe mais"));
        LocalDateTime d = n.dataHora();
        if (d.isBefore(LocalDateTime.now()) || d.getMinute() != 0 || d.getHour() < 9 || d.getHour() > 17)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário inválido (use horas cheias entre 9h e 17h, no futuro)");
        if (agendamentos.existsByDataHora(d))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse horário já foi ocupado");
        Agendamento a = new Agendamento();
        a.usuario = u;
        a.servico = s.nome;
        a.preco = s.preco;
        a.dataHora = d;
        try {
            agendamentos.saveAndFlush(a);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse horário já foi ocupado");
        }
        return new Item(a.id, a.servico, a.preco, a.dataHora);
    }

    @GetMapping("/meus")
    List<Item> meus(@RequestHeader(value = "Authorization", required = false) String h) {
        return agendamentos.findByUsuarioOrderByDataHora(auth.logado(h))
            .stream().map(a -> new Item(a.id, a.servico, a.preco, a.dataHora)).toList();
    }

    @DeleteMapping("/{id}")
    void cancelar(@RequestHeader(value = "Authorization", required = false) String h, @PathVariable Long id) {
        Usuario u = auth.logado(h);
        Agendamento a = agendamentos.findById(id)
            .filter(x -> x.usuario.id.equals(u.id))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
        agendamentos.delete(a);
    }
}
