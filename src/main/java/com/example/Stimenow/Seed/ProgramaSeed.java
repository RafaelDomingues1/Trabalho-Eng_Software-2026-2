package com.example.Stimenow.Seed;

import com.example.Stimenow.Entities.ProgramaEntity;
import com.example.Stimenow.Repositories.ProgramaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
@Order(1)
public class ProgramaSeed {

    @Bean
    CommandLineRunner iniciarProgramas(
            ProgramaRepository programaRepository){

                return args -> {


                    if(programaRepository.count() == 0){


                        ProgramaEntity intellij = new ProgramaEntity();
                        intellij.setNome("IntelliJ IDEA");
                        intellij.setDescricao("Ambiente de desenvolvimento Java");

                        ProgramaEntity vscode = new ProgramaEntity();
                        vscode.setNome("Visual Studio Code");
                        vscode.setDescricao("Editor de código");

                        ProgramaEntity chrome = new ProgramaEntity();
                        chrome.setNome("Google Chrome");
                        chrome.setDescricao("Navegador e pesquisa");

                        programaRepository.saveAll(
                                List.of(intellij, vscode, chrome)
                        );
                    }
                };
    }
}
