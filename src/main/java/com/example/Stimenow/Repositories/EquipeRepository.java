package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.EquipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EquipeRepository extends JpaRepository<EquipeEntity, UUID> {
    List<EquipeEntity> findByGerenteIdOrderByNomeAscIdAsc(UUID gerenteId);
}
