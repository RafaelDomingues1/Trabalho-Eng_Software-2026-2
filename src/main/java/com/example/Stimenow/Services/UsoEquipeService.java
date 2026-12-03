package com.example.Stimenow.Services;

import com.example.Stimenow.DTO.UsoDTO;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.RegistroUsoEntity;
import com.example.Stimenow.Entities.VinculoEquipeEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Enums.PeriodoEnum;
import com.example.Stimenow.Enums.VisaoEnum;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import com.example.Stimenow.Repositories.RegistroUsoRepository;
import com.example.Stimenow.Repositories.VinculoEquipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** GR.02 - Visualizar gráficos de uso da equipe. */
@Service
@RequiredArgsConstructor
public class UsoEquipeService {
    private static final int LIMITE_DIAS = 366;

    private final ColaboradorRepository colaboradores;
    private final EquipeRepository equipes;
    private final VinculoEquipeRepository vinculos;
    private final RegistroUsoRepository registros;

    private record Intervalo(LocalDate inicio, LocalDate fim) {}

    @Transactional(readOnly = true)
    public UsoDTO.Resumo consultar(UUID conta, UUID equipeId, VisaoEnum visao, PeriodoEnum periodo,
            LocalDate inicio, LocalDate fim, UUID colaboradorId) {
        exigirGerente(conta);                                                        // PC-1
        var equipe = equipes.findById(equipeId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada."));
        if (!equipe.getGerente().getId().equals(conta)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta equipe não pertence à sua conta.");
        }
        var intervalo = resolver(periodo, inicio, fim);                              // RN-5 e RN-6
        List<ColaboradorEntity> membros = vinculos
                .findByEquipeIdAndDataTerminoIsNullOrderByColaboradorNameAscIdAsc(equipeId).stream()
                .map(VinculoEquipeEntity::getColaborador).toList();
        if (membros.isEmpty()) {                                                     // PC-2
            return montar(visao, periodo, intervalo, null, 0, null, dias(intervalo), Map.of(), List.of(), List.of(),
                    "Esta equipe ainda não tem colaboradores vinculados.");
        }
        return visao == VisaoEnum.INDIVIDUAL
                ? individual(periodo, intervalo, membros, colaboradorId)
                : consolidada(periodo, intervalo, membros);
    }

    /** RN-3: total por dia (barras) e proporção por aplicativo (pizza). */
    private UsoDTO.Resumo individual(PeriodoEnum periodo, Intervalo intervalo,
            List<ColaboradorEntity> membros, UUID colaboradorId) {
        if (colaboradorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Selecione um colaborador para a visão individual.");
        }
        var colaborador = membros.stream().filter(m -> m.getId().equals(colaboradorId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Colaborador não encontrado nesta equipe."));
        var porDia = dias(intervalo);
        Map<LocalDate, Map<String, Long>> segmentos = new HashMap<>();
        Map<String, Long> porPrograma = new HashMap<>();
        long total = 0;
        for (RegistroUsoEntity registro : buscar(List.of(colaboradorId), intervalo)) {
            long minutos = minutos(registro);
            if (minutos <= 0) continue;
            var dia = registro.getInicio().toLocalDate();
            var nome = nomePrograma(registro);
            porDia.merge(dia, minutos, Long::sum);
            segmentos.computeIfAbsent(dia, d -> new HashMap<>()).merge(nome, minutos, Long::sum);
            porPrograma.merge(nome, minutos, Long::sum);
            total += minutos;
        }
        return montar(VisaoEnum.INDIVIDUAL, periodo, intervalo, colaborador, total, null, porDia, segmentos,
                fatias(porPrograma, total), List.of(),
                "Não há registros de uso de " + colaborador.getName() + " no período selecionado.");
    }

    /** RN-4: total da equipe por dia (barras) e média de tempo de uso por colaborador. */
    private UsoDTO.Resumo consolidada(PeriodoEnum periodo, Intervalo intervalo, List<ColaboradorEntity> membros) {
        var porDia = dias(intervalo);
        Map<LocalDate, Map<String, Long>> segmentos = new HashMap<>();
        Map<String, Long> porPrograma = new HashMap<>();
        Map<UUID, Long> porMembro = new LinkedHashMap<>();
        Map<UUID, Map<String, Long>> programasPorMembro = new HashMap<>();
        membros.forEach(m -> porMembro.put(m.getId(), 0L));
        long total = 0;
        for (RegistroUsoEntity registro : buscar(porMembro.keySet(), intervalo)) {
            long minutos = minutos(registro);
            if (minutos <= 0) continue;
            var dia = registro.getInicio().toLocalDate();
            var nome = nomePrograma(registro);
            porDia.merge(dia, minutos, Long::sum);
            segmentos.computeIfAbsent(dia, d -> new HashMap<>()).merge(nome, minutos, Long::sum);
            porPrograma.merge(nome, minutos, Long::sum);
            var membroId = registro.getColaborador().getId();
            porMembro.merge(membroId, minutos, Long::sum);
            programasPorMembro.computeIfAbsent(membroId, k -> new HashMap<>()).merge(nome, minutos, Long::sum);
            total += minutos;
        }
        final long totalEquipe = total;
        var porColaborador = membros.stream()
                .map(m -> colaboradorUso(m.getName(), porMembro.get(m.getId()), totalEquipe,
                        programasPorMembro.get(m.getId())))
                .sorted(Comparator.comparingLong(UsoDTO.ColaboradorUso::minutos).reversed()
                        .thenComparing(UsoDTO.ColaboradorUso::nome))
                .toList();
        long media = Math.round((double) total / membros.size());
        return montar(VisaoEnum.CONSOLIDADA, periodo, intervalo, null, total, media, porDia, segmentos,
                fatias(porPrograma, totalEquipe), porColaborador, "Não há registros de uso da equipe no período selecionado.");
    }

    private Intervalo resolver(PeriodoEnum periodo, LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now();
        return switch (periodo) {
            case HOJE -> new Intervalo(hoje, hoje);
            case ULTIMOS_7_DIAS -> new Intervalo(hoje.minusDays(6), hoje);
            case ULTIMOS_30_DIAS -> new Intervalo(hoje.minusDays(29), hoje);
            case PERSONALIZADO -> {
                if (inicio == null || fim == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Informe a data inicial e a data final.");
                }
                if (inicio.isAfter(fim)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A data inicial não pode ser posterior à data final.");
                }
                if (ChronoUnit.DAYS.between(inicio, fim) >= LIMITE_DIAS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "O intervalo personalizado deve ter no máximo " + LIMITE_DIAS + " dias.");
                }
                yield new Intervalo(inicio, fim);
            }
        };
    }

    private List<RegistroUsoEntity> buscar(java.util.Collection<UUID> ids, Intervalo intervalo) {
        return registros.buscarPorColaboradoresEPeriodo(ids, intervalo.inicio().atStartOfDay(),
                intervalo.fim().plusDays(1).atStartOfDay());
    }

    /** Todos os dias do intervalo começam com zero, para o gráfico de barras ficar contínuo. */
    private TreeMap<LocalDate, Long> dias(Intervalo intervalo) {
        var mapa = new TreeMap<LocalDate, Long>();
        intervalo.inicio().datesUntil(intervalo.fim().plusDays(1)).forEach(dia -> mapa.put(dia, 0L));
        return mapa;
    }

    private long minutos(RegistroUsoEntity registro) {
        return Duration.between(registro.getInicio(), registro.getFim()).toMinutes();
    }

    private List<UsoDTO.Fatia> fatias(Map<String, Long> mapa, long total) {
        return mapa.entrySet().stream().map(e -> fatia(e.getKey(), e.getValue(), total))
                .sorted(Comparator.comparingLong(UsoDTO.Fatia::minutos).reversed()
                        .thenComparing(UsoDTO.Fatia::nome))
                .toList();
    }

    private UsoDTO.Fatia fatia(String nome, long minutos, long total) {
        double percentual = total == 0 ? 0 : Math.round(minutos * 1000.0 / total) / 10.0;
        return new UsoDTO.Fatia(nome, minutos, formatar(minutos), percentual);
    }

    private UsoDTO.ColaboradorUso colaboradorUso(String nome, long minutos, long total, Map<String, Long> programas) {
        double percentual = total == 0 ? 0 : Math.round(minutos * 1000.0 / total) / 10.0;
        return new UsoDTO.ColaboradorUso(nome, minutos, formatar(minutos), percentual, segmentosDoDia(programas));
    }

    private UsoDTO.Resumo montar(VisaoEnum visao, PeriodoEnum periodo, Intervalo intervalo,
            ColaboradorEntity colaborador, long total, Long media, Map<LocalDate, Long> porDia,
            Map<LocalDate, Map<String, Long>> segmentos, List<UsoDTO.Fatia> porPrograma, List<UsoDTO.ColaboradorUso> porColaborador,
            String mensagemSemDados) {
        boolean semDados = total == 0;
        var dias = porDia.entrySet().stream()
                .map(e -> new UsoDTO.Dia(e.getKey(), e.getValue(), formatar(e.getValue()),
                        segmentosDoDia(segmentos.get(e.getKey()))))
                .toList();
        return new UsoDTO.Resumo(visao, periodo, intervalo.inicio(), intervalo.fim(),
                colaborador == null ? null : colaborador.getId(), colaborador == null ? null : colaborador.getName(),
                total, formatar(total), media, media == null ? null : formatar(media),
                dias, porPrograma, porColaborador, semDados, semDados ? mensagemSemDados : null);
    }

    private String nomePrograma(RegistroUsoEntity registro) {
        var programa = registro.getPrograma();
        return programa == null ? "Aplicativo desconhecido" : programa.getNome();
    }

    private List<UsoDTO.Segmento> segmentosDoDia(Map<String, Long> mapa) {
        if (mapa == null) return List.of();
        return mapa.entrySet().stream()
                .map(e -> new UsoDTO.Segmento(e.getKey(), e.getValue(), formatar(e.getValue())))
                .sorted(Comparator.comparingLong(UsoDTO.Segmento::minutos).reversed()
                        .thenComparing(UsoDTO.Segmento::nome))
                .toList();
    }

    /** RN-1: horas e minutos no formato "Xh Ymin". */
    public static String formatar(long minutos) {
        return (minutos / 60) + "h " + (minutos % 60) + "min";
    }

    private void exigirGerente(UUID conta) {
        if (conta == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar.");
        }
        var colaborador = colaboradores.findById(conta).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre novamente na sua conta para continuar."));
        if (colaborador.getPerfil() != PerfilEnum.GERENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu perfil não permite esta operação.");
        }
    }
}
