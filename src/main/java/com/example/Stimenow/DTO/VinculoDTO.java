package com.example.Stimenow.DTO;

import com.example.Stimenow.Entities.FilhoEntity;
import java.util.UUID;
import com.example.Stimenow.Enums.PerfilFamiliar;

public record VinculoDTO(UUID id, String nome, String familia, PerfilFamiliar perfil) {
    public static VinculoDTO de(FilhoEntity filho) {
        return new VinculoDTO(filho.getId(), filho.getNome(), filho.getFamilia().getNome(), filho.getPerfil());
    }
}
