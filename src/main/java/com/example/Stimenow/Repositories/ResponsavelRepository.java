package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.ResponsavelEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResponsavelRepository extends JpaRepository<ResponsavelEntity, UUID> {
    Optional<ResponsavelEntity> findByUsuario(String usuario);
}
