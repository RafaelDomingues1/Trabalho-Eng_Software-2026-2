package com.example.Stimenow.Repositories;

import com.example.Stimenow.Entities.RegistroUsoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RegistroUsoRepository extends JpaRepository<RegistroUsoEntity, UUID> {


    @Query("""
            select r from Registro_Uso r
            left join fetch r.programa
            where r.colaborador.id in :ids
              and r.fim is not null
              and r.inicio >= :de and r.inicio < :ate
            order by r.inicio
            """)
    List<RegistroUsoEntity> buscarPorColaboradoresEPeriodo(@Param("ids") Collection<UUID> ids,
            @Param("de") LocalDateTime de, @Param("ate") LocalDateTime ate);
}
