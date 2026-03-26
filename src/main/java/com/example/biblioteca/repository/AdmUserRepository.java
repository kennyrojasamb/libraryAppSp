package com.example.biblioteca.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.biblioteca.model.AdmUser;

@Repository
public interface AdmUserRepository extends JpaRepository<AdmUser, Long> {

    //servono per la sicurezza e per cercare un utente per username
    Optional<AdmUser> findByUsername(String username);

    boolean existsByUsername(String username);
    
}