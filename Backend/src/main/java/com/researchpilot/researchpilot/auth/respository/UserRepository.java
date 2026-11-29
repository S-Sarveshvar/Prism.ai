package com.researchpilot.researchpilot.auth.respository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.researchpilot.researchpilot.auth.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    public boolean existsByEmail(String email);
}
