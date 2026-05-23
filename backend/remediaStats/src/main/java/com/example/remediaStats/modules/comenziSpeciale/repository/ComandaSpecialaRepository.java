package com.example.remediaStats.modules.comenziSpeciale.repository;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import com.example.remediaStats.modules.comenziSpeciale.model.ComandaSpeciala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pentru comenzile speciale.
 */
@Repository
public interface ComandaSpecialaRepository extends JpaRepository<ComandaSpeciala, Long> {

    List<ComandaSpeciala> findByIdUser(Long idUser);

    List<ComandaSpeciala> findByStatusComanda(EnumStatusComanda statusComanda);

    List<ComandaSpeciala> findByUrgenta(EnumUrgenta urgenta);

    @Query("""
            SELECT c
            FROM ComandaSpeciala c
            WHERE (:idUser IS NULL OR c.idUser = :idUser)
              AND (:status IS NULL OR c.statusComanda = :status)
              AND (:urgenta IS NULL OR c.urgenta = :urgenta)
              AND (
                    :search IS NULL OR TRIM(:search) = ''
                    OR LOWER(c.numePacient) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(c.denumireComerciala) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(c.telefon) LIKE LOWER(CONCAT('%', :search, '%'))
                  )
            """)
    List<ComandaSpeciala> search(
            @Param("idUser") Long idUser,
            @Param("status") EnumStatusComanda status,
            @Param("urgenta") EnumUrgenta urgenta,
            @Param("search") String search
    );
}
