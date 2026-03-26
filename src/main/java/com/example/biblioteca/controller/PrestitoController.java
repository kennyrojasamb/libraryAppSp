package com.example.biblioteca.controller;

import com.example.biblioteca.model.Prestito;
import com.example.biblioteca.service.PrestitoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/prestiti")
public class PrestitoController {

    private final PrestitoService prestitoService;

    public PrestitoController(PrestitoService prestitoService) {
        this.prestitoService = prestitoService;
    }

    // GET /api/prestiti
    @GetMapping
    public ResponseEntity<List<Prestito>> findAll() {
        return ResponseEntity.ok(prestitoService.findAll());
    }

    // GET /api/prestiti/1
    @GetMapping("/{id}")
    public ResponseEntity<Prestito> findById(@PathVariable Long id) {
        return ResponseEntity.ok(prestitoService.findById(id));
    }

    // GET /api/prestiti/attivi
    @GetMapping("/attivi")
    public ResponseEntity<List<Prestito>> findAttivi() {
        return ResponseEntity.ok(prestitoService.findAttivi());
    }

    // GET /api/prestiti/utente/1
    @GetMapping("/utente/{utenteId}")
    public ResponseEntity<List<Prestito>> findByUtente(@PathVariable Long utenteId) {
        return ResponseEntity.ok(prestitoService.findByUtente(utenteId));
    }

    // POST /api/prestiti
    @PostMapping
    public ResponseEntity<Prestito> save(@Valid @RequestBody Prestito prestito) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestitoService.save(prestito));
    }

    // PUT /api/prestiti/1/restituisci
    @PutMapping("/{id}/restituisci")
    public ResponseEntity<Prestito> restituisci(@PathVariable Long id) {
        return ResponseEntity.ok(prestitoService.restituisci(id));
    }

    // DELETE /api/prestiti/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        prestitoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
