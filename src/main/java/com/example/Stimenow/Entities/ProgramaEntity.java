package com.example.Stimenow.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Entity (name = "Programa")
public class ProgramaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank (message = "O nome do aplicativo não pode estar vazio")
    private String nome;

    private String descricao;


    @OneToMany(mappedBy = "programa")
    private List<RegistroUsoEntity> registros;
}
