package com.example.Stimenow.Enums;

public enum PerfilFamiliar {
    RESPONSAVEL, FILHO;

    public boolean podeConsultarMembros() {
        return this == RESPONSAVEL;
    }
}
