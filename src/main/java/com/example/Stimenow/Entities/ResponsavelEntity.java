package com.example.Stimenow.Entities;

import com.example.Stimenow.Enums.PerfilFamiliar;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity (name = "Responsavel")
@Getter
@NoArgsConstructor
public class ResponsavelEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true)
    private String usuario;
    @Column(nullable = false)
    private String senhaHash;
    @ManyToOne(optional = false)
    private FamiliaEntity familia;

    public PerfilFamiliar getPerfil() {
        return PerfilFamiliar.RESPONSAVEL;
    }

    public ResponsavelEntity(String usuario, String senhaHash, FamiliaEntity familia) {
        this.usuario = usuario;
        this.senhaHash = senhaHash;
        this.familia = familia;
    }
}
