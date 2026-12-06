package com.example.Stimenow.Controllers;

import com.example.Stimenow.DTO.CadastroUsuarioDTO;
import com.example.Stimenow.Services.ColaboradorServices;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class AuthController {
    private final ColaboradorServices colaboradores;

    @PostMapping(path = "/cadastro", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CadastroUsuarioDTO.Resposta> cadastrar(@Valid @RequestBody CadastroUsuarioDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(colaboradores.cadastrar(dados));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> entradaInvalida(MethodArgumentNotValidException erro) {
        var campo = erro.getBindingResult().getFieldError();
        String mensagem = campo == null ? "Confira os dados do cadastro." : campo.getDefaultMessage();
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(Map.of("mensagem", mensagem));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> erroDeCadastro(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).cacheControl(CacheControl.noStore())
                .body(Map.of("mensagem", erro.getReason()));
    }
}
