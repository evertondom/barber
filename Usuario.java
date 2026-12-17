package com.barbearia;

import jakarta.persistence.*;

@Entity
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nome;
    @Column(unique = true)
    public String login;
    public String senhaHash;
    public String token;
    public Boolean admin = false;
}
