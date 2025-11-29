package com.ondev.spring_security_refresh_token.repositories;

import com.ondev.spring_security_refresh_token.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}