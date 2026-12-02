package com.example.Stimenow.Services;

import com.example.Stimenow.DTO.*;
import com.example.Stimenow.Entities.*;
import com.example.Stimenow.Repositories.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GestaoFamilias {
    private static final Logger log = LoggerFactory.getLogger(GestaoFamilias.class);
    private final FamiliaRepository familias;
    private final FilhoRepository filhos;

    @Transactional
    public VinculoDTO ingressar(UUID dispositivo, IngressoDTO pedido) {
        if (filhos.findByDispositivo(dispositivo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este dispositivo já está vinculado.");
        }
        String codigo = pedido.codigo().strip().toUpperCase(Locale.ROOT);
        FamiliaEntity familia = familias.findByCodigo(codigo)
                .filter(f -> f.getExpiraEm() == null || f.getExpiraEm().isAfter(Instant.now()))
                .orElseThrow(() -> {
                    log.warn("F.01: tentativa com código desconhecido ou expirado");
                    return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                            "Código inválido ou expirado. Confira com seu responsável e tente novamente.");
                });
        FilhoEntity filho = new FilhoEntity(familia, pedido.nome().strip(), dispositivo);
        return VinculoDTO.de(filhos.saveAndFlush(filho));
    }
}
