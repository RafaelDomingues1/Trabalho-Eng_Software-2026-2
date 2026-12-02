package com.example.Stimenow.Entities;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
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
