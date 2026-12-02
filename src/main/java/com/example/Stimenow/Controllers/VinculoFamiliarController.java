package com.example.Stimenow.Controllers;

import com.example.Stimenow.DTO.*;
import com.example.Stimenow.Repositories.FilhoRepository;
import com.example.Stimenow.Services.GestaoFamilias;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/vinculo")
@RequiredArgsConstructor
public class VinculoFamiliarController {
    private final GestaoFamilias gestao;
    private final FilhoRepository filhos;

    @GetMapping
    public ResponseEntity<?> consultar(@CookieValue(name="stime_dispositivo", required=false) UUID dispositivo,
                                      HttpServletResponse resposta) {
        if (dispositivo == null) {
            dispositivo = UUID.randomUUID();
            resposta.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("stime_dispositivo", dispositivo.toString())
                    .httpOnly(true).sameSite("Strict").path("/api").maxAge(31536000).build().toString());
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(filhos.findByDispositivo(dispositivo).map(VinculoDTO::de));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VinculoDTO entrar(@CookieValue("stime_dispositivo") UUID dispositivo,
                             @Valid @RequestBody IngressoDTO pedido) {
        return gestao.ingressar(dispositivo, pedido);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> rejeitado(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).body(Map.of("mensagem", erro.getReason()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> conflito() {
        return ResponseEntity.status(409).body(Map.of("mensagem",
                "Nome já usado nesta família ou dispositivo já vinculado. Confira o vínculo e o nome."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> camposInvalidos() {
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Informe o código e um nome de até 50 caracteres."));
    }
}
