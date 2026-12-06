package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.ColaboradorEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ColaboradorRepository extends JpaRepository<ColaboradorEntity, UUID> {
    Optional<ColaboradorEntity> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Colaborador c where c.id = :id")
    Optional<ColaboradorEntity> buscarParaAtualizar(@Param("id") UUID id);
}
