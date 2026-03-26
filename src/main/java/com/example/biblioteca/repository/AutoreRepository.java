package com.example.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.biblioteca.model.Autore;


public interface AutoreRepository extends JpaRepository<Autore, Long> {

    List<Autore> findByNomeContainingIgnoreCase(String nome);

    boolean existsByNome(String nome);
    
    



}