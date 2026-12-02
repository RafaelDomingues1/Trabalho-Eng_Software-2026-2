package com.example.Stimenow.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginResponsavelDTO(@NotBlank @Size(max=100) String usuario,
                                 @NotBlank @Size(max=72) String senha) {}
