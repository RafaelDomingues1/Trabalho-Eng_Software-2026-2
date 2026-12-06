package com.example.Stimenow.Services;

import com.example.Stimenow.Entities.RegistroUsoEntity;
import com.example.Stimenow.Repositories.ProgramaRepository;
import com.example.Stimenow.Repositories.RegistroUsoRepository;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Monitoramento {
    public record Intervalo(UUID id, String aplicativo, LocalDateTime inicio, LocalDateTime fim) {}

    private final RegistroUsoRepository registros;
    private final ProgramaRepository programas;

    public Monitoramento(RegistroUsoRepository registros, ProgramaRepository programas) {
        this.registros = registros;
        this.programas = programas;
    }

    @Transactional
    public UUID iniciarRegistro() {
        var programa = programas.findAll(org.springframework.data.domain.PageRequest.of(0, 1,
            org.springframework.data.domain.Sort.by("nome", "id"))).stream().findFirst().orElseThrow();
        var fim = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        var intervalo = new RegistroUsoEntity();
        intervalo.setPrograma(programa);
        intervalo.setInicio(fim.minusMinutes(5));
        intervalo.setFim(fim);
        return registros.save(intervalo).getId();
    }

    @Transactional(readOnly = true)
    public Intervalo consultar(UUID id) {
        var registro = registros.findById(id).orElseThrow();
        return new Intervalo(id, registro.getPrograma().getNome(), registro.getInicio(), registro.getFim());
    }
}
