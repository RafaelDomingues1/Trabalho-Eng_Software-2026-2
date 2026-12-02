package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.RegistroUsoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RegistroUsoRepository extends JpaRepository<RegistroUsoEntity, UUID> {
}
