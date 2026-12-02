package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.CodigoEquipeEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CodigoEquipeRepository extends JpaRepository<CodigoEquipeEntity, String> {
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<CodigoEquipeEntity> findByCodigoAndAtivoTrue(String codigo);
}
