package com.example.Stimenow.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "codigo_equipe")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class CodigoEquipeEntity {
    @Id
    @Column(length = 64)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id", nullable = false)
    private EquipeEntity equipe;

    @Column(nullable = false)
    private boolean ativo;

    public CodigoEquipeEntity(String codigo, EquipeEntity equipe, boolean ativo) {
        this.codigo = codigo;
        this.equipe = equipe;
        this.ativo = ativo;
    }
}
