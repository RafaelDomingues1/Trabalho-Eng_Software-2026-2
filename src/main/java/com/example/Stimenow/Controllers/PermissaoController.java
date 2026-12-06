package com.example.Stimenow.Controllers;

import com.example.Stimenow.Services.Monitoramento;
import com.example.Stimenow.Services.SistemaOperacional;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.WebUtils;

@RestController
@RequestMapping("/api/monitoramento")
public class PermissaoController {
    private static final String REGISTRO = "v01.intervalo";
    private final SistemaOperacional sistema;
    private final Monitoramento monitoramento;

    public PermissaoController(SistemaOperacional sistema, Monitoramento monitoramento) {
        this.sistema = sistema;
        this.monitoramento = monitoramento;
    }

    public record Tela(String etapa, Monitoramento.Intervalo intervalo) {}

    @GetMapping
    public Tela abrir(HttpSession sessao) {
        var id = (UUID) sessao.getAttribute(REGISTRO);
        return id == null ? new Tela("explicacao", null) : new Tela("ativo", monitoramento.consultar(id));
    }

    @PostMapping("/solicitar")
    public SistemaOperacional.EstadoPermissao solicitarPermissao() {
        sistema.abrirConfiguracoes();
        return sistema.consultarPermissao();
    }

    @PostMapping("/retornar")
    public Tela aoRetornar(HttpSession sessao) {
        synchronized (WebUtils.getSessionMutex(sessao)) {
            if (sistema.consultarPermissao() == SistemaOperacional.EstadoPermissao.NEGADA) {
                return new Tela("negado", null);
            }
            if (sessao.getAttribute(REGISTRO) == null) {
                sessao.setAttribute(REGISTRO, monitoramento.iniciarRegistro());
            }
            return abrir(sessao);
        }
    }
}
