package com.example.biblioteca.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.biblioteca.model.Utente;
import com.example.biblioteca.repository.UtenteRepository;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    public UtenteService(
            UtenteRepository utenteRepository,
            PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //READ

    public List<Utente> findAll() {
        return utenteRepository.findAll();
    }

    

    public Utente findById(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Utente non trovato con id: " + id));
    }

    public Utente findByEmail(String email) {
        return utenteRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException(
                        "Utente non trovato con email: "
                                + email));
    }

    public Utente findByUsername(String username) {
        return utenteRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        "Utente non trovato: " + username));
    }

          //creado un metodo per cercare utente con nome, rsispodne list perch possono erre piu de uno 
    public List<Utente> findByName(String name) {
        return utenteRepository.findByNomeContainingIgnoreCase(name);
    }




    //CREATE


    //bliobiotecario per creare utenti - senza credenziali web
    public Utente save (Utente utente){
        if (utenteRepository.existsByEmail(utente.getEmail())) {
            throw new RuntimeException("Email già registrata: "+ utente.getEmail());
        }
        return utenteRepository.save(utente);

    }

    // usato dalla registrazione pubblica web
    // con username e password
    public Utente registra(Utente utente) {
        if (utenteRepository.existsByEmail(utente.getEmail())) {
            throw new RuntimeException("Email già registrata!");
        }
        if (utenteRepository.existsByUsername(
                utente.getUsername())) {
            throw new RuntimeException(
                    "Username già esistente!");
        }
        // hash della password
        utente.setPassword(
                passwordEncoder.encode(
                        utente.getPassword()));
        return utenteRepository.save(utente);
    }





    //UPDATE

    // public Utente update (Long id, Utente utenteAggiornato){
    //     Utente utente = findById(id);
    //     utente.setNome(utenteAggiornato.getNome());
    //     utente.setEmail(utenteAggiornato.getEmail());
    //     utente.setUsername(utenteAggiornato.getUsername());
    //     utente.setPassword(utenteAggiornato.getPassword());
    //     return utenteRepository.save(utente);

    // }

    public Utente update(Long id, Utente utenteAggiornato) {
     Utente utente = findById(id);
    utente.setNome(utenteAggiornato.getNome());
    utente.setEmail(utenteAggiornato.getEmail());

    // aggiorna username solo se non è vuoto
    if (utenteAggiornato.getUsername() != null &&
            !utenteAggiornato.getUsername().isEmpty()) {
        utente.setUsername(utenteAggiornato.getUsername());
    }

    if (utenteAggiornato.getPassword() != null &&
            !utenteAggiornato.getPassword().isEmpty()) {
        utente.setPassword(
            passwordEncoder.encode(
                utenteAggiornato.getPassword()));
    }


    return utenteRepository.save(utente);
}


    //DELETE

    public void delete (Long id){
        Utente utente = findById(id);
        utenteRepository.delete(utente);
    }




}
