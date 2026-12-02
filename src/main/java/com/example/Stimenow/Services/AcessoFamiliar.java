package com.example.Stimenow.Services;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.Stimenow.DTO.LoginResponsavelDTO;
import com.example.Stimenow.DTO.PainelFamiliaDTO;
import com.example.Stimenow.Entities.FamiliaEntity;
import com.example.Stimenow.Entities.FilhoEntity;
import com.example.Stimenow.Entities.ResponsavelEntity;
import com.example.Stimenow.Enums.PerfilFamiliar;
import com.example.Stimenow.Repositories.FilhoRepository;
import com.example.Stimenow.Repositories.ResponsavelRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AcessoFamiliar {
    private final ResponsavelRepository responsaveis;
    private final FilhoRepository filhos;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();

    public UUID autenticar(LoginResponsavelDTO login) {
        return responsaveis.findByUsuario(login.usuario().strip())
                .filter(r -> senhas.matches(login.senha(), r.getSenhaHash()))
                .map(ResponsavelEntity::getId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas."));
    }

    @Transactional(readOnly = true)
    public PainelFamiliaDTO consultarPainel(UUID contaNaSessao, UUID dispositivo) {
        if (contaNaSessao != null) {
            ResponsavelEntity conta = responsaveis.findById(contaNaSessao)
                    .orElseThrow(AcessoFamiliar::loginNecessario);
            verificarPermissao(conta.getPerfil());
            FamiliaEntity familia = conta.getFamilia();
            var nomes = filhos.findByFamiliaIdOrderByNomeAsc(familia.getId())
                    .stream().map(FilhoEntity::getNome).toList();
            return new PainelFamiliaDTO(familia.getNome(), nomes);
        }
        if (dispositivo != null) {
            filhos.findByDispositivo(dispositivo).ifPresent(f -> verificarPermissao(f.getPerfil()));
        }
        throw loginNecessario();
    }

    private static void verificarPermissao(PerfilFamiliar perfil) {
        if (!perfil.podeConsultarMembros()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O painel exige o perfil de responsável.");
        }
    }

    private static ResponseStatusException loginNecessario() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre com a conta do responsável.");
    }
}
