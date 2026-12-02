package com.example.Stimenow.Entities;

import com.example.Stimenow.Enums.PerfilFamiliar;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Locale;
import java.util.UUID;

@Entity (name = "Filho")
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"familia_id", "nome_chave"}))
@Getter
@NoArgsConstructor
public class FilhoEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "familia_id")
    private FamiliaEntity familia;
    @Column(nullable = false)
    private String nome;
    @Column(name = "nome_chave", nullable = false)
    private String nomeChave;
    @Column(unique = true, nullable = false)
    private UUID dispositivo;

    public PerfilFamiliar getPerfil() {
        return PerfilFamiliar.FILHO;
    }

    public FilhoEntity(FamiliaEntity familia, String nome, UUID dispositivo) {
        this.familia = familia;
        this.nome = nome;
        this.nomeChave = nome.toLowerCase(Locale.ROOT);
        this.dispositivo = dispositivo;
    }
}
