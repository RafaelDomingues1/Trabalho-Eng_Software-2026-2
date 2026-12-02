package com.example.Stimenow.Controllers;

import com.example.Stimenow.DTO.EquipeDTO;
import com.example.Stimenow.Services.VinculoEquipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
public class EquipeController {
    // O login corporativo deve gravar o ID autenticado na sessão do servidor.
    public static final String CONTA = "contaCorporativaId";
    private final VinculoEquipeService vinculos;

    @GetMapping("/vinculo")
    public ResponseEntity<EquipeDTO.Vinculo> consultar(@SessionAttribute(name = CONTA, required = false) UUID conta) {
        return vinculos.consultar(conta)
                .map(vinculo -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(vinculo))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build());
    }

    @PostMapping(path = "/vinculo", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EquipeDTO.Vinculo> ingressar(@SessionAttribute(name = CONTA, required = false) UUID conta,
            @Valid @RequestBody EquipeDTO.Ingresso ingresso) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(vinculos.ingressar(conta, ingresso.codigo()));
    }

    @PostMapping(path = "/vinculo/{id}/saida", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EquipeDTO.Vinculo> decidirSaida(@SessionAttribute(name = CONTA, required = false) UUID conta,
            @PathVariable UUID id, @Valid @RequestBody EquipeDTO.Saida saida) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(vinculos.decidirSaida(conta, id, saida.confirmar()));
    }

    @GetMapping("/painel")
    public ResponseEntity<List<EquipeDTO.Painel>> painel(@SessionAttribute(name = CONTA, required = false) UUID conta) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(vinculos.painel(conta));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> rejeitado(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).cacheControl(CacheControl.noStore())
                .body(Map.of("mensagem", erro.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalido(MethodArgumentNotValidException erro) {
        var mensagem = erro.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(Map.of("mensagem", mensagem));
    }
}
