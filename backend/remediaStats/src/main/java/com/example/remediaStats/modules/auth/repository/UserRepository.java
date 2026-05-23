package com.example.remediaStats.modules.auth.repository;

import com.example.remediaStats.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pentru User
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Caută utilizator după username
     */
    Optional<User> findByUsername(String username);
}
