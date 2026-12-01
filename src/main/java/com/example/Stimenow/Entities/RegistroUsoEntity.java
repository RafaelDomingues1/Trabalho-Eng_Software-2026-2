package com.example.Stimenow.Entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
public class RegistroUsoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "colabrador_id")
    private ColaboradorEntity colaborador;

    @ManyToOne
    @JoinColumn(name = "programa_id")
    private ProgramaEntity programa;

    private LocalDateTime inicio;

    private LocalDateTime fim;

}

