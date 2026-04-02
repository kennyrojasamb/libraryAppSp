package com.example.biblioteca.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.biblioteca.model.Prestito;
import com.example.biblioteca.repository.PrestitoRepository;

@Service
public class PrestitoService {

private final PrestitoRepository prestitoRepository;

public PrestitoService(PrestitoRepository prestitoRepository){
    this.prestitoRepository = prestitoRepository;
}



//READ

public List<Prestito> findAll(){
    return prestitoRepository.findAll();
}

public Prestito findById(Long id){
    return prestitoRepository.findById(id)
    .orElseThrow(()-> new RuntimeException("Prestito non trovato con id: " + id));
}

public List<Prestito> findByUtente(Long idUtente){
    return prestitoRepository.findByUtenteId(idUtente);
}

public List<Prestito> findAttivi(){
    return prestitoRepository.findByDataRestituzioneEffettivaNull();
}


//CREATE

public Prestito save(Prestito prestito) {
        // Logica di business: il libro non può essere già in prestito
        boolean libroInPrestito = prestitoRepository
            .existsByLibroIdAndDataRestituzioneEffettivaIsNull(
                prestito.getLibro().getId()
            );

        if (libroInPrestito) {
            throw new RuntimeException("Il libro è già in prestito!");
        }

        return prestitoRepository.save(prestito);
    }


//UPDATE

public Prestito restituisci (Long id){
    Prestito prestito = findById(id);
    // Logica di business: non puoi restituire un libro già restituito
        if (prestito.getDataRestituzioneEffettiva() != null) {
            throw new RuntimeException("Il prestito è già stato restituito!");
        }

        prestito.setDataRestituzioneEffettiva(LocalDate.now());
        return prestitoRepository.save(prestito);
}



//DELETE
public void delete (Long id){
    Prestito prestito = findById(id);
    prestitoRepository.delete(prestito);
}

}
