package com.example.remediaStats.modules.comenziNormale.repository;

import com.example.remediaStats.model.ComandaNormala;
import com.example.remediaStats.enums.EnumStatusComanda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pentru ComandaNormala
 */
@Repository
public interface ComandaNormalaRepository extends JpaRepository<ComandaNormala, Long> {
    
    /**
     * Caută comenzi după utilizator (ID user)
     */
    List<ComandaNormala> findByIdUser(Long idUser);
    
    /**
     * Caută comenzi după status
     */
    List<ComandaNormala> findByStatusComanda(EnumStatusComanda statusComanda);
}
