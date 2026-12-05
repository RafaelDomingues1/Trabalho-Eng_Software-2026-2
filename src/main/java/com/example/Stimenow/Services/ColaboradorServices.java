package com.example.Stimenow.Services;

import com.example.Stimenow.DTO.CadastroUsuarioDTO;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ColaboradorServices {
    private final ColaboradorRepository colaboradores;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();

    public CadastroUsuarioDTO.Resposta cadastrar(CadastroUsuarioDTO dados) {
        if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72 || dados.senha().indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use uma senha mais curta ou remova caracteres inválidos.");
        }

        String usuario = dados.usuario().toLowerCase(Locale.ROOT);
        String email = dados.email().toLowerCase(Locale.ROOT);
        if (usuario.length() > 100 || email.length() > 254) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Confira o tamanho do usuário e do e-mail.");
        }
        if (colaboradores.existsByUsernameIgnoreCase(usuario) || colaboradores.existsByEmailIgnoreCase(email)) {
            throw cadastroDuplicado();
        }

        var colaborador = new ColaboradorEntity();
        colaborador.setName(dados.nome().strip());
        colaborador.setUsername(usuario);
        colaborador.setEmail(email);
        colaborador.setEspecializacao(dados.especializacao().strip());
        colaborador.setPassword(senhas.encode(dados.senha()));
        colaborador.setPerfil(PerfilEnum.COLABORADOR);

        try {
            var salvo = colaboradores.saveAndFlush(colaborador);
            return new CadastroUsuarioDTO.Resposta(salvo.getId(), salvo.getName(), salvo.getUsername(),
                    salvo.getEmail(), salvo.getEspecializacao(), salvo.getPerfil());
        } catch (DataIntegrityViolationException erro) {
            if (erro.getMostSpecificCause() instanceof SQLException causa && "23505".equals(causa.getSQLState())) {
                throw cadastroDuplicado();
            }
            throw erro;
        }
    }

    private static ResponseStatusException cadastroDuplicado() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Usuário ou e-mail já cadastrado.");
    }
}
