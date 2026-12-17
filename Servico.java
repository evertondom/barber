package com.barbearia;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Servico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nome;
    public BigDecimal preco;
}
