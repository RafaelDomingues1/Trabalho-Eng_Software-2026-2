package com.example.Stimenow.Controllers;

import com.example.Stimenow.Services.SistemaOperacional.EstadoPermissao;
import com.example.Stimenow.Services.SistemaOperacionalSimulado;
import org.springframework.web.bind.annotation.*;

@RestController
public class ConfiguracoesSimuladasController {
    private final SistemaOperacionalSimulado simulador;

    public ConfiguracoesSimuladasController(SistemaOperacionalSimulado simulador) {
        this.simulador = simulador;
    }

    @PostMapping("/api/monitoramento/simulador")
    public void definirPermissao(@RequestParam EstadoPermissao escolha) {
        simulador.definirPermissao(escolha);
        simulador.fecharConfiguracoes();
    }
}
