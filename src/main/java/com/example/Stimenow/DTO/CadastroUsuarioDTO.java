package com.example.Stimenow.DTO;

import com.example.Stimenow.Enums.PerfilEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CadastroUsuarioDTO(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter até 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe o usuário.")
        @Pattern(regexp = "(?U)[^\\s\\p{Cntrl}]+", message = "O usuário não pode conter espaços nem caracteres de controle.")
        @Size(max = 100, message = "O usuário deve ter até 100 caracteres.")
        String usuario,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "O e-mail deve ter até 254 caracteres.")
        String email,

        @NotBlank(message = "Informe a especialização.")
        @Size(max = 100, message = "A especialização deve ter até 100 caracteres.")
        String especializacao,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 10, max = 72, message = "A senha deve ter entre 10 e 72 caracteres.")
        String senha
) {
    public record Resposta(UUID id, String nome, String usuario, String email,
                           String especializacao, PerfilEnum perfil) {}
}
