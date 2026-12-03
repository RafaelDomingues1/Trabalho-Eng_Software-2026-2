package com.example.Stimenow.Seed;

import com.example.Stimenow.Entities.CodigoEquipeEntity;
import com.example.Stimenow.Entities.EquipeEntity;
import com.example.Stimenow.Entities.VinculoEquipeEntity;
import com.example.Stimenow.Repositories.CodigoEquipeRepository;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import com.example.Stimenow.Repositories.VinculoEquipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;


@Component
@Profile("demo")
@Order(20)
@RequiredArgsConstructor
public class UsoEquipeDemoSeed implements CommandLineRunner {
    private static final List<String> USUARIOS = List.of("ana", "bruno", "carlos", "daniela", "eduardo");

    private final ColaboradorRepository colaboradores;
    private final EquipeRepository equipes;
    private final CodigoEquipeRepository codigos;
    private final VinculoEquipeRepository vinculos;

    @Override
    @Transactional
    public void run(String... args) {
        var gerente = colaboradores.findByUsername("cb01-gerente").orElse(null);
        if (gerente == null) return;
        var equipe = equipes.findByGerenteIdOrderByNomeAscIdAsc(gerente.getId()).stream()
                .filter(e -> "Desenvolvimento".equals(e.getNome())).findFirst()
                .orElseGet(() -> {
                    var nova = equipes.save(new EquipeEntity("Desenvolvimento", gerente));
                    codigos.save(new CodigoEquipeEntity("DEV-303", nova, true));
                    return nova;
                });
        for (String usuario : USUARIOS) {
            colaboradores.findByUsername(usuario).ifPresent(colaborador -> {
                if (vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId()).isEmpty()) {
                    vinculos.save(new VinculoEquipeEntity(colaborador, equipe, Instant.parse("2026-11-01T00:00:00Z")));
                }
            });
        }
    }
}
