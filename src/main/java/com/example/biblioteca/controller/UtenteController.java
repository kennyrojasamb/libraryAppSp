package com.example.biblioteca.controller;


import com.example.biblioteca.model.Utente;
import com.example.biblioteca.service.UtenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/utenti")
public class UtenteController {

    private final UtenteService utenteService;

    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    // GET /api/utenti
    @GetMapping
    public ResponseEntity<List<Utente>> findAll() {
        return ResponseEntity.ok(utenteService.findAll());
    }
    // get /api/utenti/cerca
    @GetMapping("/cerca")
    public ResponseEntity<List<Utente>> findByName(@RequestParam String name) {
        return ResponseEntity.ok(utenteService.findByName(name));
    }


    // GET /api/utenti/1
    @GetMapping("/{id}")
    public ResponseEntity<Utente> findById(@PathVariable Long id) {
        return ResponseEntity.ok(utenteService.findById(id));
    }

    // POST /api/utenti
    @PostMapping
    public ResponseEntity<Utente> save(@Valid @RequestBody Utente utente) {
        return ResponseEntity.status(HttpStatus.CREATED).body(utenteService.save(utente));
    }

    // PUT /api/utenti/1
    @PutMapping("/{id}")
    public ResponseEntity<Utente> update(@PathVariable Long id,@Valid @RequestBody Utente utente) {
        return ResponseEntity.ok(utenteService.update(id, utente));
    }

    // DELETE /api/utenti/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        utenteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}