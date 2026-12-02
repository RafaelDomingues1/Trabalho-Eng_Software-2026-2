package com.example.Stimenow.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "equipe")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class EquipeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gerente_id", nullable = false)
    private ColaboradorEntity gerente;

    public EquipeEntity(String nome, ColaboradorEntity gerente) {
        this.nome = nome;
        this.gerente = gerente;
    }
}
