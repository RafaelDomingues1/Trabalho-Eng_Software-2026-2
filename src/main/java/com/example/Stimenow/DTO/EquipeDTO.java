package com.example.Stimenow.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class EquipeDTO {
    private EquipeDTO() {}

    public record Ingresso(
            @NotBlank(message = "Informe o código da equipe.")
            @Size(max = 64, message = "O código da equipe deve ter até 64 caracteres.") String codigo) {}

    public record Saida(
            @NotNull(message = "Informe se deseja confirmar a saída.") Boolean confirmar) {}

    public record Vinculo(UUID id, UUID equipeId, String equipe, Instant dataInicio, Instant dataTermino) {}

    public record Membro(UUID id, String nome, Instant dataInicio) {}

    public record Painel(UUID id, String equipe, List<Membro> membros) {}
}
