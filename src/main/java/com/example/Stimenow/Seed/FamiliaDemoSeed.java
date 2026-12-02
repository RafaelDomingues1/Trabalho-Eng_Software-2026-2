package com.example.Stimenow.Seed;

import com.example.Stimenow.Entities.*;
import com.example.Stimenow.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class FamiliaDemoSeed implements CommandLineRunner {
    private final FamiliaRepository familias;
    private final ResponsavelRepository responsaveis;

    @Transactional
    public void run(String... args) {
        criarConta("oliveira", "Família Oliveira", "CASA-724");
        criarConta("lima", "Família Lima", "LIMA-285");
        familias.findByCodigo("ANTIGO-1").orElseGet(() ->
                familias.save(new FamiliaEntity("Convite expirado", "ANTIGO-1", Instant.EPOCH)));
    }

    private void criarConta(String usuario, String nome, String codigo) {
        FamiliaEntity familia = familias.findByCodigo(codigo)
                .orElseGet(() -> familias.save(new FamiliaEntity(nome, codigo, null)));
        responsaveis.findByUsuario(usuario).orElseGet(() -> responsaveis.save(
                new ResponsavelEntity(usuario, new BCryptPasswordEncoder().encode("AulaF01-2026"), familia)));
    }
}
