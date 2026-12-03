package com.example.Stimenow.Seed;

import com.example.Stimenow.Entities.CodigoEquipeEntity;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.EquipeEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.CodigoEquipeRepository;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
@Order(10)
@RequiredArgsConstructor
public class EquipeDemoSeed implements CommandLineRunner {
    private static final String COLABORADOR = "cb01-colaborador";
    private static final String GERENTE = "cb01-gerente";

    private final ColaboradorRepository colaboradores;
    private final EquipeRepository equipes;
    private final CodigoEquipeRepository codigos;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();

    public static boolean ehContaDemo(String usuario) {
        return COLABORADOR.equals(usuario) || GERENTE.equals(usuario);
    }

    @Override
    @Transactional
    public void run(String... args) {
        var gerente = conta(GERENTE, "Gerente CB.01", PerfilEnum.GERENTE);
        conta(COLABORADOR, "Colaborador CB.01", PerfilEnum.COLABORADOR);
        var plataforma = convite("TIME-101", "Plataforma", gerente);
        convite("TIME-202", "Produto", gerente);
        codigos.findById("TIME-REVOGADO").orElseGet(() ->
                codigos.save(new CodigoEquipeEntity("TIME-REVOGADO", plataforma, false)));
    }

    private ColaboradorEntity conta(String usuario, String nome, PerfilEnum perfil) {
        return colaboradores.findByUsername(usuario).orElseGet(() -> {
            var conta = new ColaboradorEntity();
            conta.setUsername(usuario);
            conta.setName(nome);
            conta.setEmail(usuario + "@demo.invalid");
            conta.setEspecializacao("Demonstração");
            conta.setPassword(senhas.encode("AulaCB01-2026"));
            conta.setPerfil(perfil);
            return colaboradores.save(conta);
        });
    }

    private EquipeEntity convite(String codigo, String nome, ColaboradorEntity gerente) {
        return codigos.findById(codigo).orElseGet(() -> {
            var equipe = equipes.save(new EquipeEntity(nome, gerente));
            return codigos.save(new CodigoEquipeEntity(codigo, equipe, true));
        }).getEquipe();
    }
}
