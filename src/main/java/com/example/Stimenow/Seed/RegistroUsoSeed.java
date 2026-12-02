package com.example.Stimenow.Seed;


import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.ProgramaEntity;
import com.example.Stimenow.Entities.RegistroUsoEntity;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.ProgramaRepository;
import com.example.Stimenow.Repositories.RegistroUsoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class RegistroUsoSeed {

    @Bean
    @Order(3)
    CommandLineRunner iniciarRegistros(
            RegistroUsoRepository registroUsoRepository,
            ColaboradorRepository colaboradorRepository,
            ProgramaRepository programaRepository
    ) {

        return args -> {

            if (registroUsoRepository.count() == 0) {

                ColaboradorEntity ana =
                        colaboradorRepository.findByUsername("ana").orElseThrow();

                ColaboradorEntity bruno =
                        colaboradorRepository.findByUsername("bruno").orElseThrow();

                ColaboradorEntity carlos =
                        colaboradorRepository.findByUsername("carlos").orElseThrow();

                ColaboradorEntity daniela =
                        colaboradorRepository.findByUsername("daniela").orElseThrow();

                ColaboradorEntity eduardo =
                        colaboradorRepository.findByUsername("eduardo").orElseThrow();

                ProgramaEntity intellij =
                        programaRepository.findByNome("IntelliJ IDEA").orElseThrow();

                ProgramaEntity vscode =
                        programaRepository.findByNome("Visual Studio Code").orElseThrow();

                ProgramaEntity chrome =
                        programaRepository.findByNome("Google Chrome").orElseThrow();

                List<RegistroUsoEntity> registros = new ArrayList<>();

                // ANA
                adicionar(registros, ana, intellij, "2026-11-23T08:00", "2026-11-23T10:00");
                adicionar(registros, ana, intellij, "2026-11-24T08:00", "2026-11-24T11:00");
                adicionar(registros, ana, vscode, "2026-11-25T09:00", "2026-11-25T11:30");
                adicionar(registros, ana, intellij, "2026-11-26T08:00", "2026-11-26T12:00");
                adicionar(registros, ana, chrome, "2026-11-27T09:00", "2026-11-27T10:30");

                // BRUNO
                adicionar(registros, bruno, intellij, "2026-11-23T09:00", "2026-11-23T12:00");
                adicionar(registros, bruno, vscode, "2026-11-24T08:00", "2026-11-24T10:00");
                adicionar(registros, bruno, intellij, "2026-11-25T08:00", "2026-11-25T12:00");
                adicionar(registros, bruno, intellij, "2026-11-26T09:00", "2026-11-26T11:00");
                adicionar(registros, bruno, chrome, "2026-11-27T08:00", "2026-11-27T11:00");

                // CARLOS
                adicionar(registros, carlos, vscode, "2026-11-23T10:00", "2026-11-23T13:00");
                adicionar(registros, carlos, chrome, "2026-11-24T09:00", "2026-11-24T11:00");
                adicionar(registros, carlos, vscode, "2026-11-25T08:00", "2026-11-25T12:00");
                adicionar(registros, carlos, chrome, "2026-11-26T10:00", "2026-11-26T13:00");
                adicionar(registros, carlos, vscode, "2026-11-27T08:00", "2026-11-27T10:00");

                // DANIELA
                adicionar(registros, daniela, chrome, "2026-11-23T08:00", "2026-11-23T10:00");
                adicionar(registros, daniela, chrome, "2026-11-24T08:00", "2026-11-24T12:00");
                adicionar(registros, daniela, vscode, "2026-11-25T09:00", "2026-11-25T11:00");
                adicionar(registros, daniela, chrome, "2026-11-26T08:00", "2026-11-26T11:00");
                adicionar(registros, daniela, chrome, "2026-11-27T08:00", "2026-11-27T12:00");

                // EDUARDO
                adicionar(registros, eduardo, intellij, "2026-11-23T08:00", "2026-11-23T11:00");
                adicionar(registros, eduardo, intellij, "2026-11-24T09:00", "2026-11-24T11:00");
                adicionar(registros, eduardo, chrome, "2026-11-25T08:00", "2026-11-25T10:00");
                adicionar(registros, eduardo, intellij, "2026-11-26T08:00", "2026-11-26T12:00");
                adicionar(registros, eduardo, vscode, "2026-11-27T09:00", "2026-11-27T12:00");

                registroUsoRepository.saveAll(registros);
            }
        };
    }

    private void adicionar(
            List<RegistroUsoEntity> registros,
            ColaboradorEntity colaborador,
            ProgramaEntity programa,
            String inicio,
            String fim) {

        RegistroUsoEntity registro = new RegistroUsoEntity();

        registro.setColaborador(colaborador);
        registro.setPrograma(programa);
        registro.setInicio(LocalDateTime.parse(inicio));
        registro.setFim(LocalDateTime.parse(fim));

        registros.add(registro);

    }


}






