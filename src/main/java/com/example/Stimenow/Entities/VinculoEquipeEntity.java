package com.example.Stimenow.Entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vinculo_equipe")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class VinculoEquipeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "colaborador_id", nullable = false)
    private ColaboradorEntity colaborador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id", nullable = false)
    private EquipeEntity equipe;

    @Column(name = "data_inicio", nullable = false, updatable = false)
    private Instant dataInicio;

    @Column(name = "data_termino")
    private Instant dataTermino;

    public VinculoEquipeEntity(ColaboradorEntity colaborador, EquipeEntity equipe, Instant dataInicio) {
        this.colaborador = colaborador;
        this.equipe = equipe;
        this.dataInicio = dataInicio;
    }

    public void encerrar(Instant dataTermino) {
        this.dataTermino = dataTermino;
    }
}
