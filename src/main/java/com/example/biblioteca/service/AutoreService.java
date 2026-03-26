package com.example.biblioteca.service;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.biblioteca.model.Autore;
import com.example.biblioteca.repository.AutoreRepository;



@Service
public class AutoreService {

    private final AutoreRepository autoreRepository;

    public AutoreService(AutoreRepository autoreRepository) {
        this.autoreRepository = autoreRepository;
    }

    //CREATE
    
    public Autore save (Autore autore){
        if (autoreRepository.existsByNome(autore.getNome())) {
            throw new RuntimeException(
                    "Autore già esistente: "
                            + autore.getNome());
        }

        return autoreRepository.save(autore);
    }

    //READ

    // Trova totalità degli autori
    public List<Autore> findAll() {
        return autoreRepository.findAll();
    }

    public Autore findById(Long id) {
        return autoreRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Autore non trovato con id: " + id));
    }

    // Trova autori per nome
    public List<Autore> findByNome(String nome) {
        return autoreRepository.findByNomeContainingIgnoreCase(nome);
    }


    public List<Autore> findByNomeOrAll(String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return autoreRepository.findByNomeContainingIgnoreCase(keyword);
        }
        // Se la keyword è vuota, restituisci tutto
        return autoreRepository.findAll();
    }


    //UPDATE
    public Autore update(Long id, Autore autoreAggiornato){
        Autore autore = findById(id);
        autore.setNome(autoreAggiornato.getNome());
        autore.setNazionalita(autoreAggiornato.getNazionalita());
        return autoreRepository.save(autoreAggiornato);

    }

    //DELETE

    public void delete(Long id){
        Autore autore = findById(id);
        autoreRepository.delete(autore);
    }
}
