package com.barbearia;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    boolean existsByDataHora(LocalDateTime dataHora);
    List<Agendamento> findByDataHoraGreaterThanEqualAndDataHoraLessThan(LocalDateTime ini, LocalDateTime fim);
    List<Agendamento> findByUsuarioOrderByDataHora(Usuario usuario);
}
