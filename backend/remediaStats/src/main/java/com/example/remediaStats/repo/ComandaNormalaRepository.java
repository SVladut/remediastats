package com.example.remediaStats.repo;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.model.ComandaNormala;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComandaNormalaRepository extends JpaRepository<ComandaNormala, Long> {
    List<ComandaNormala> findByIdUser(Long idUser);
    List<ComandaNormala> findByStatusComanda(EnumStatusComanda statusComanda);
    List<ComandaNormala> findByIdUserAndStatusComanda(Long idUser, EnumStatusComanda statusComanda);
}