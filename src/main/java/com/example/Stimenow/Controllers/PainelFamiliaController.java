package com.example.Stimenow.Controllers;

import com.example.Stimenow.DTO.*;
import com.example.Stimenow.Services.AcessoFamiliar;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/responsavel")
@RequiredArgsConstructor
public class PainelFamiliaController {
    private static final String CONTA = "responsavelId";
    private final AcessoFamiliar acesso;

    @PostMapping(path="/login", consumes=MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void entrar(@Valid @RequestBody LoginResponsavelDTO login, HttpServletRequest request) {
        UUID id = acesso.autenticar(login);
        HttpSession sessao = request.getSession();
        request.changeSessionId();
        sessao.setAttribute(CONTA, id);
    }

    @PostMapping(path="/logout", consumes=MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        if (sessao != null) sessao.invalidate();
    }

    @GetMapping("/painel")
    public ResponseEntity<PainelFamiliaDTO> painel(HttpServletRequest request,
            @CookieValue(name="stime_dispositivo", required=false) UUID dispositivo) {
        HttpSession sessao = request.getSession(false);
        UUID conta = sessao == null ? null : (UUID) sessao.getAttribute(CONTA);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(acesso.consultarPainel(conta, dispositivo));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> rejeitado(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).cacheControl(CacheControl.noStore())
                .body(Map.of("mensagem", erro.getReason()));
    }
}
