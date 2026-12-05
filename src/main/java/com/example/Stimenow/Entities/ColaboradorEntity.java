package com.example.Stimenow.Entities;


import java.util.List;
import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.example.Stimenow.Enums.PerfilEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Entity(name= "Colaborador")
public class ColaboradorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank (message = "O campo não pode estar em branco")
    private String name;

    @NotBlank()
    @Pattern(regexp = "\\S+", message = "O campo (username) não deve conter espaços")
    @Column(unique = true)
    private String username;

    @NotBlank (message = "A especializacao não pode estar em branco")
    private String especializacao;

    @Email(message = "O campo (email) deve possuir um e-mail válido")
    @Column(unique = true)
    String email;

    @Length(min = 10, max = 100, message = "A senha deve conter entre 10 e 100 caracteres")
    private String password;

    @Enumerated(EnumType.STRING)
    private PerfilEnum perfil;

    @OneToMany(mappedBy = "colaborador")
    private List<RegistroUsoEntity> registros;

}
