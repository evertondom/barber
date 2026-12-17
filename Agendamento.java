package com.barbearia;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "dataHora"))
public class Agendamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Usuario usuario;
    public String servico;
    public BigDecimal preco;
    public LocalDateTime dataHora;
}
