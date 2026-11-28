package fr.miage.access.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity // → table "serveur"
public class Serveur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String adresseIp;                 // → colonne adresse_ip (texte : "192.168.1.10")

    @Enumerated(EnumType.STRING)              // stocke "DEV", "PROD"… en texte
    private Environnement environnement;      // → colonne environnement

    private String systemeExploitation;       // → colonne systeme_exploitation

    @Enumerated(EnumType.STRING)
    private StatutServeur statut;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // formulaire <input type="date">
    private LocalDate dateMiseEnService;      // → colonne date_mise_en_service

    public Serveur() { // constructeur vide obligatoire pour JPA
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdresseIp() { return adresseIp; }
    public void setAdresseIp(String adresseIp) { this.adresseIp = adresseIp; }

    public Environnement getEnvironnement() { return environnement; }
    public void setEnvironnement(Environnement environnement) { this.environnement = environnement; }

    public String getSystemeExploitation() { return systemeExploitation; }
    public void setSystemeExploitation(String systemeExploitation) { this.systemeExploitation = systemeExploitation; }

    public StatutServeur getStatut() { return statut; }
    public void setStatut(StatutServeur statut) { this.statut = statut; }

    public LocalDate getDateMiseEnService() { return dateMiseEnService; }
    public void setDateMiseEnService(LocalDate dateMiseEnService) { this.dateMiseEnService = dateMiseEnService; }
    public long getAncienneteJours() {
        if (dateMiseEnService == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dateMiseEnService, LocalDate.now());
    }
}