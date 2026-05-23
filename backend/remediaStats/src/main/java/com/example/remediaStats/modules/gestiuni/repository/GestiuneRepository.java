package com.example.remediaStats.modules.gestiuni.repository;

import com.example.remediaStats.modules.gestiuni.model.Gestiune;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pentru Gestiune
 */
@Repository
public interface GestiuneRepository extends JpaRepository<Gestiune, Long> {
    
    /**
     * Caută gestiune după cod
     */
    Optional<Gestiune> findByCod(String cod);
    
    /**
     * Caută toate gestiunile active
     */
    List<Gestiune> findByActivaTrue();
    
    /**
     * Caută gestiuni după nume (partial)
     */
    @Query("SELECT g FROM Gestiune g WHERE LOWER(g.nume) LIKE LOWER(CONCAT('%', :nume, '%'))")
    List<Gestiune> findByNumeContaining(@Param("nume") String nume);
}
