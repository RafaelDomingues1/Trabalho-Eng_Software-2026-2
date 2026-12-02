package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.FilhoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface FilhoRepository extends JpaRepository<FilhoEntity, UUID> {
    Optional<FilhoEntity> findByDispositivo(UUID dispositivo);
    List<FilhoEntity> findByFamiliaIdOrderByNomeAsc(UUID familiaId);
}
