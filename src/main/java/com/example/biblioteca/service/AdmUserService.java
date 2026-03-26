package com.example.biblioteca.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.biblioteca.model.AdmUser;
import com.example.biblioteca.repository.AdmUserRepository;

@Service
public class AdmUserService {

    private final AdmUserRepository admUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdmUserService(
            AdmUserRepository admUserRepository,
            PasswordEncoder passwordEncoder) {
        this.admUserRepository = admUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // READ
    public List<AdmUser> findAll() {
        return admUserRepository.findAll();
    }

    public AdmUser findById(Long id) {
        return admUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Admin non trovato con id: " + id));
    }

    // CREATE
    public AdmUser save(AdmUser admUser) {
    
        if (admUserRepository.existsByUsername(admUser.getUsername())) {
            throw new RuntimeException(
                    "Username già esistente: "
                            + admUser.getUsername());
        }
        // ecncede prima di salvare
        admUser.setPassword(
                passwordEncoder.encode(
                        admUser.getPassword()));
        return admUserRepository.save(admUser);
    }

    // UPDATE
    public AdmUser update(Long id, AdmUser admUserAggiornato) {
        AdmUser admUser = findById(id);
        admUser.setUsername(admUserAggiornato.getUsername());
        admUser.setPassword(admUserAggiornato.getPassword());
        return admUserRepository.save(admUser);
    }

    // DELETE
    public void delete(Long id) {
        AdmUser admUser = findById(id);
        admUserRepository.delete(admUser);
    }

}
