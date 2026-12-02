package com.example.Stimenow.Controllers;

import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Seed.EquipeDemoSeed;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@Profile("demo")
@RequestMapping("/api/equipes/demo")
@RequiredArgsConstructor
public class AcessoEquipeDemoController {
    private final ColaboradorRepository colaboradores;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();

    public record Login(@NotBlank @Size(max = 100) String usuario, @NotBlank @Size(max = 72) String senha) {}

    public record Conta(PerfilEnum perfil) {}

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> entrar(@Valid @RequestBody Login login, HttpServletRequest request) {
        String usuario = login.usuario().strip();
        var conta = Optional.of(usuario).filter(EquipeDemoSeed::ehContaDemo)
                .flatMap(colaboradores::findByUsername)
                .filter(c -> senhas.matches(login.senha(), c.getPassword()));
        if (conta.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore())
                    .body(Map.of("mensagem", "Credenciais de demonstração inválidas."));
        }
        var sessao = request.getSession();
        request.changeSessionId();
        sessao.setAttribute(EquipeController.CONTA, conta.get().getId());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Conta(conta.get().getPerfil()));
    }

    @PostMapping(path = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> sair(HttpServletRequest request) {
        var sessao = request.getSession(false);
        if (sessao != null) {
            sessao.removeAttribute(EquipeController.CONTA);
        }
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
}
