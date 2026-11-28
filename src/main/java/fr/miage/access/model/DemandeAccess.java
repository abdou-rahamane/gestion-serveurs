package fr.miage.access.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity // → table "demande_acces"
public class DemandeAccess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomDemandeur;              // → nom_demandeur

    @Column(nullable = false)
    private String email;

    // Entités INDÉPENDANTES (énoncé) : pas de @ManyToOne, juste l'id du serveur cible
    @Column(nullable = false)
    private Long serveurId;                   // → serveur_id

    @Enumerated(EnumType.STRING)
    private NiveauAcces niveauAcces;          // → niveau_acces

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDemande;            // → date_demande

    @Enumerated(EnumType.STRING)
    private StatutDemande statut;

    public DemandeAccess() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomDemandeur() { return nomDemandeur; }
    public void setNomDemandeur(String nomDemandeur) { this.nomDemandeur = nomDemandeur; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getServeurId() { return serveurId; }
    public void setServeurId(Long serveurId) { this.serveurId = serveurId; }

    public NiveauAcces getNiveauAcces() { return niveauAcces; }
    public void setNiveauAcces(NiveauAcces niveauAcces) { this.niveauAcces = niveauAcces; }

    public LocalDate getDateDemande() { return dateDemande; }
    public void setDateDemande(LocalDate dateDemande) { this.dateDemande = dateDemande; }

    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande statut) { this.statut = statut; }
}