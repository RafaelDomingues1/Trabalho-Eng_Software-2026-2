package com.example.Stimenow.Entities;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity (name = "Registro_Uso")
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

    @CreationTimestamp
    private LocalDateTime createdAt;

}

