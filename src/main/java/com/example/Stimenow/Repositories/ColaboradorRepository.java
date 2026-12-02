package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.ColaboradorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ColaboradorRepository extends JpaRepository<ColaboradorEntity, UUID> {
    Optional<ColaboradorEntity> findByUsername(String username);
}
