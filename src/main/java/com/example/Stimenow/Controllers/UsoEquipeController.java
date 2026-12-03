package com.example.Stimenow.Controllers;

import com.example.Stimenow.DTO.UsoDTO;
import com.example.Stimenow.Enums.PeriodoEnum;
import com.example.Stimenow.Enums.VisaoEnum;
import com.example.Stimenow.Services.UsoEquipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/** GR.02 - gráficos de uso da equipe. Exige sessão corporativa de GERENTE. */
@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
public class UsoEquipeController {
    private final UsoEquipeService uso;


    @GetMapping("/{equipeId}/uso")
    public ResponseEntity<UsoDTO.Resumo> consultar(
            @SessionAttribute(name = EquipeController.CONTA, required = false) UUID conta,
            @PathVariable UUID equipeId,
            @RequestParam(defaultValue = "CONSOLIDADA") VisaoEnum visao,
            @RequestParam(defaultValue = "ULTIMOS_7_DIAS") PeriodoEnum periodo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) UUID colaboradorId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(uso.consultar(conta, equipeId, visao, periodo, inicio, fim, colaboradorId));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> rejeitado(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).cacheControl(CacheControl.noStore())
                .body(Map.of("mensagem", erro.getReason()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException erro) {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                .body(Map.of("mensagem", "Valor inválido para o parâmetro '" + erro.getName() + "'."));
    }
}
