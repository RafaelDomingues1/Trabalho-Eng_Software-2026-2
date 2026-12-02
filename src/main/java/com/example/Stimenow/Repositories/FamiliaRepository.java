package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.FamiliaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface FamiliaRepository extends JpaRepository<FamiliaEntity, UUID> {
    Optional<FamiliaEntity> findByCodigo(String codigo);
}
