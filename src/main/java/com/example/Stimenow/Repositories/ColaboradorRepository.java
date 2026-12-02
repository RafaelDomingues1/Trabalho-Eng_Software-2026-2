package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.RegistroUsoEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ColaboradorRepository extends JpaRepository<RegistroUsoEntity, UUID> {
    List<ColaboradorEntity> findByPerfil(PerfilEnum perfil);
}
