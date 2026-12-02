package com.example.Stimenow.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IngressoDTO(@NotBlank @Size(max = 32) String codigo,
                          @NotBlank @Size(max = 50) String nome) {}
