package com.example.Stimenow.Services;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class SistemaOperacionalSimulado implements SistemaOperacional {
    private boolean configuracoesAbertas;
    private EstadoPermissao permissao = EstadoPermissao.NEGADA;

    public void abrirConfiguracoes() {
        configuracoesAbertas = true;
    }

    public void definirPermissao(EstadoPermissao escolha) {
        if (!configuracoesAbertas) {
            throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.CONFLICT, "Abra as configurações primeiro.");
        }
        permissao = escolha;
    }

    public EstadoPermissao consultarPermissao() {
        return permissao;
    }

    public void fecharConfiguracoes() {
        configuracoesAbertas = false;
    }
}
