package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.VinculoEquipeEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VinculoEquipeRepository extends JpaRepository<VinculoEquipeEntity, UUID> {
    @EntityGraph(attributePaths = "equipe")
    Optional<VinculoEquipeEntity> findByColaboradorIdAndDataTerminoIsNull(UUID colaboradorId);

    @EntityGraph(attributePaths = "colaborador")
    List<VinculoEquipeEntity> findByEquipeIdAndDataTerminoIsNullOrderByColaboradorNameAscIdAsc(UUID equipeId);
}
