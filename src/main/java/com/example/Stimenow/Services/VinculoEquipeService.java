package com.example.Stimenow.Services;

import com.example.Stimenow.DTO.EquipeDTO;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.VinculoEquipeEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.CodigoEquipeRepository;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import com.example.Stimenow.Repositories.VinculoEquipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VinculoEquipeService {
    private final ColaboradorRepository colaboradores;
    private final CodigoEquipeRepository codigos;
    private final VinculoEquipeRepository vinculos;
    private final EquipeRepository equipes;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EquipeDTO.Vinculo ingressar(UUID conta, String codigo) {
        ColaboradorEntity colaborador = exigirPerfil(conta, PerfilEnum.COLABORADOR, true);
        if (vinculos.findByColaboradorIdAndDataTerminoIsNull(conta).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já está vinculado a uma equipe.");
        }
        var convite = codigos.findByCodigoAndAtivoTrue(codigo.strip().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Código de equipe inválido ou revogado. Confira com seu gerente."));
        var vinculo = new VinculoEquipeEntity(colaborador, convite.getEquipe(), Instant.now());
        return dto(vinculos.save(vinculo));
    }

    @Transactional(readOnly = true)
    public Optional<EquipeDTO.Vinculo> consultar(UUID conta) {
        exigirPerfil(conta, PerfilEnum.COLABORADOR, false);
        return vinculos.findByColaboradorIdAndDataTerminoIsNull(conta).map(this::dto);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EquipeDTO.Vinculo decidirSaida(UUID conta, UUID vinculoId, boolean confirmar) {
        exigirPerfil(conta, PerfilEnum.COLABORADOR, true);
        var vinculo = vinculos.findByColaboradorIdAndDataTerminoIsNull(conta)
                .filter(ativo -> ativo.getId().equals(vinculoId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Este vínculo não está mais ativo. Consulte sua equipe atual."));
        if (confirmar) {
            vinculo.encerrar(Instant.now());
        }
        return dto(vinculo);
    }

    @Transactional(readOnly = true)
    public List<EquipeDTO.Painel> painel(UUID conta) {
        exigirPerfil(conta, PerfilEnum.GERENTE, false);
        return equipes.findByGerenteIdOrderByNomeAscIdAsc(conta).stream()
                .map(equipe -> new EquipeDTO.Painel(equipe.getId(), equipe.getNome(),
                        vinculos.findByEquipeIdAndDataTerminoIsNullOrderByColaboradorNameAscIdAsc(equipe.getId())
                                .stream()
                                .map(vinculo -> new EquipeDTO.Membro(vinculo.getColaborador().getId(),
                                        vinculo.getColaborador().getName(), vinculo.getDataInicio()))
                                .toList()))
                .toList();
    }

    private ColaboradorEntity exigirPerfil(UUID conta, PerfilEnum perfil, boolean bloquear) {
        if (conta == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre na sua conta para continuar.");
        }
        var colaborador = (bloquear ? colaboradores.buscarParaAtualizar(conta) : colaboradores.findById(conta))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Entre novamente na sua conta para continuar."));
        if (colaborador.getPerfil() != perfil) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu perfil não permite esta operação.");
        }
        return colaborador;
    }

    private EquipeDTO.Vinculo dto(VinculoEquipeEntity vinculo) {
        var equipe = vinculo.getEquipe();
        return new EquipeDTO.Vinculo(vinculo.getId(), equipe.getId(), equipe.getNome(),
                vinculo.getDataInicio(), vinculo.getDataTermino());
    }
}
