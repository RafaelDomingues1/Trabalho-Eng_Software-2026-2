package com.example.Stimenow.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "Familia")
@Getter
@NoArgsConstructor
public class FamiliaEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String nome;
    @Column(unique = true, nullable = false)
    private String codigo;
    private Instant expiraEm;

    public FamiliaEntity(String nome, String codigo, Instant expiraEm) {
        this.nome = nome;
        this.codigo = codigo;
        this.expiraEm = expiraEm;
    }
}
