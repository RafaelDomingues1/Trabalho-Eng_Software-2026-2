package com.example.Stimenow.Seed;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
public class ColaboradorSeed {

    @Bean
    @Order(2)
    CommandLineRunner iniciarColaboradores(ColaboradorRepository colaboradorRepository) {

        return args -> {

            if(colaboradorRepository.count() == 0) {

                ColaboradorEntity gerente = new ColaboradorEntity();
                gerente.setName("Rafael Domingues");
                gerente.setUsername("rafadodo");
                gerente.setEmail("rafael@stime.com");
                gerente.setPassword("1234567890");
                gerente.setEspecializacao("Desenvolvimento");
                gerente.setPerfil(PerfilEnum.GERENTE);


                ColaboradorEntity ana = new ColaboradorEntity();
                ana.setName("Ana Silva");
                ana.setUsername("ana");
                ana.setEspecializacao("Desenvolvimento");
                ana.setEmail("ana@stime.com");
                ana.setPassword("1234567890");
                ana.setPerfil(PerfilEnum.COLABORADOR);


                ColaboradorEntity bruno = new ColaboradorEntity();
                bruno.setName("Bruno Costa");
                bruno.setUsername("bruno");
                bruno.setEspecializacao("Engenharia de Software");
                bruno.setEmail("bruno@stime.com");
                bruno.setPassword("1234567890");
                bruno.setPerfil(PerfilEnum.COLABORADOR);


                ColaboradorEntity carlos = new ColaboradorEntity();
                carlos.setName("Carlos Mendes");
                carlos.setUsername("carlos");
                carlos.setEspecializacao("Design");
                carlos.setEmail("carlos@stime.com");
                carlos.setPassword("1234567890");
                carlos.setPerfil(PerfilEnum.COLABORADOR);


                ColaboradorEntity daniela = new ColaboradorEntity();
                daniela.setName("Daniela Souza");
                daniela.setUsername("daniela");
                daniela.setEspecializacao("Testes de Software");
                daniela.setEmail("daniela@stime.com");
                daniela.setPassword("1234567890");
                daniela.setPerfil(PerfilEnum.COLABORADOR);


                ColaboradorEntity eduardo = new ColaboradorEntity();
                eduardo.setName("Eduardo Lima");
                eduardo.setUsername("eduardo");
                eduardo.setEspecializacao("Desenvolvimento");
                eduardo.setEmail("eduardo@stime.com");
                eduardo.setPassword("1234567890");
                eduardo.setPerfil(PerfilEnum.COLABORADOR);

                colaboradorRepository.saveAll(List.of(
                        gerente,
                        ana,
                        bruno,
                        carlos,
                        daniela,
                        eduardo
                ));
            }
        };
    }
}
