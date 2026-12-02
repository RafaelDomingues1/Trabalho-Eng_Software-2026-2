package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.ProgramaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProgramaRepository extends JpaRepository<ProgramaEntity, UUID> {
    Optional<ProgramaEntity> findByNome(String nome);
}
