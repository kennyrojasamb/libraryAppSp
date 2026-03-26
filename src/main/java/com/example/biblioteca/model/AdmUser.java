package com.example.biblioteca.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "adm_user")
public class AdmUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private String password;

    private String roles;

    @OneToOne
    @JoinColumn(name = "utenti_id")
    private Utente utente;

}
