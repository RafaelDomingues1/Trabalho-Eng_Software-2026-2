package com.example.Stimenow.DTO;

import com.example.Stimenow.Enums.PeriodoEnum;
import com.example.Stimenow.Enums.VisaoEnum;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class UsoDTO {
    private UsoDTO() {}

    /** Tempo de um aplicativo dentro de um dia (segmento da barra empilhada). */
    public record Segmento(String nome, long minutos, String formatado) {}

    /** Tempo total de uso em um dia (gráfico de barras), com a divisão por aplicativo. */
    public record Dia(LocalDate dia, long minutos, String formatado, List<Segmento> programas) {}

    /** Fatia de tempo: por aplicativo (pizza, visão individual) ou por colaborador (visão consolidada). */
    public record Fatia(String nome, long minutos, String formatado, double percentual) {}

    /** Tempo de um colaborador no período, com a divisão por aplicativo (barra empilhada). */
    public record ColaboradorUso(String nome, long minutos, String formatado, double percentual,
            List<Segmento> programas) {}

    /**
     * Resposta do GR.02. Todos os tempos vêm em minutos e já formatados como "Xh Ymin" (RN-1).
     * {@code porPrograma} traz o tempo por aplicativo no período (pizza e legenda das barras).
     * Na visão individual {@code mediaMinutos} é nulo.
     * Na visão consolidada {@code porColaborador} e a média por colaborador são preenchidos.
     * Quando {@code semDados} é verdadeiro, {@code mensagem} traz o texto amigável da RN-7.
     */
    public record Resumo(VisaoEnum visao, PeriodoEnum periodo, LocalDate inicio, LocalDate fim,
            UUID colaboradorId, String colaborador,
            long totalMinutos, String totalFormatado,
            Long mediaMinutos, String mediaFormatada,
            List<Dia> porDia, List<Fatia> porPrograma, List<ColaboradorUso> porColaborador,
            boolean semDados, String mensagem) {}
}
