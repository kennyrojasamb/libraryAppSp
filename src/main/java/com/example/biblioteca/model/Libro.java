package com.example.biblioteca.model;


import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name = "libri")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titolo;

    @Column(nullable = false, unique = true)
    private String isbn;

    @Column(name = "anno_pubblicazione", nullable = false)
    private int annoPubblicazione;

    @ManyToOne
    @JoinColumn(name = "id_autore", nullable = false)
    private Autore autore;

}
