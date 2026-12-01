package com.example.Stimenow.Entities;


import com.example.Stimenow.PerfilEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;
import java.util.UUID;

@Data
@Entity(name= "Colaborador")
public class ColaboradorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank (message = "O campo não pode estar em branco")
    private String name;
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
