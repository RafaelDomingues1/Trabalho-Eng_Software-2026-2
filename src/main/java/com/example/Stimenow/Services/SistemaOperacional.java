package com.example.Stimenow.Services;

public interface SistemaOperacional {
    enum EstadoPermissao { CONCEDIDA, NEGADA }

    void abrirConfiguracoes();
    EstadoPermissao consultarPermissao();
}
