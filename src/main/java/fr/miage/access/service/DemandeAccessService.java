package fr.miage.access.service;

import fr.miage.access.model.*;
import fr.miage.access.repository.DemandeAccessRepository;
import fr.miage.access.repository.ServeurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/*
 * INTÉRÊT DE LA COUCHE SERVICE : les 3 RÈGLES MÉTIER de Q2.4 sont ici, et nulle part ailleurs.
 * Le contrôleur (ou une future API REST) appelle soumettre() : les règles s'appliquent
 * toujours, sans être recopiées. Le contrôleur ne gère que le HTTP.
 */
@Service
public class DemandeAccessService {

    private final DemandeAccessRepository demandeAccessRepository;
    private final ServeurRepository serveurRepository; // pour connaître le statut du serveur cible (R1)
    private final int adminMax;                        // valeur de acces.admin.max (R2)

    // @Value("${acces.admin.max}") : Spring injecte la valeur de la propriété (application.properties)
    public DemandeAccessService(DemandeAccessRepository demandeAccessRepository,
                               ServeurRepository serveurRepository,
                               @Value("${acces.admin.max}") int adminMax) {
        this.demandeAccessRepository = demandeAccessRepository;
        this.serveurRepository = serveurRepository;
        this.adminMax = adminMax;
    }

    // ===== CRUD (modèle : LivreService du prof) =====

    public List<DemandeAccess> lister() {
        return demandeAccessRepository.findAll();
    }

    public void supprimer(Long id) {
        demandeAccessRepository.deleteById(id);
    }

    // ===== Q2.4 : soumettre une demande en vérifiant les 3 règles métier =====
    public DemandeAccess soumettre(DemandeAccess demande) {

        // Serveur cible (absent → 404)
        Serveur serveur = serveurRepository.findById(demande.getServeurId())
                .orElseThrow(() -> new ServeurIntrouvableException(demande.getServeurId()));

        // R1 : pas de nouvelle demande sur un serveur Hors ligne ou en Maintenance
        if (serveur.getStatut() == StatutServeur.HORS_LIGNE
                || serveur.getStatut() == StatutServeur.MAINTENANCE) {
            throw new DemandeAccessIntrouvableException("Le serveur " + serveur.getNom() + " est "
                    + serveur.getStatut() + " : aucune nouvelle demande n'est acceptée.");
        }

        // R3 : doublon — l'utilisateur (email) a déjà un accès actif (APPROUVEE)
        //      ou une demande en cours (EN_ATTENTE) sur ce même serveur
        boolean dejaActif = demandeAccessRepository.existsByEmailAndServeurIdAndStatut(
                demande.getEmail(), serveur.getId(), StatutDemande.APPROUVEE);
        boolean dejaEnAttente = demandeAccessRepository.existsByEmailAndServeurIdAndStatut(
                demande.getEmail(), serveur.getId(), StatutDemande.EN_ATTENTE);
        if (dejaActif || dejaEnAttente) {
            throw new DemandeAccessIntrouvableException(demande.getEmail()
                    + " a déjà un accès actif ou une demande en cours sur " + serveur.getNom() + ".");
        }

        // R2 : ADMIN accordé seulement si (admins actifs sur ce serveur) < acces.admin.max
        if (demande.getNiveauAcces() == NiveauAcces.ADMIN) {
            long adminsActifs = demandeAccessRepository.countByServeurIdAndNiveauAccesAndStatut(
                    serveur.getId(), NiveauAcces.ADMIN, StatutDemande.APPROUVEE);
            if (adminsActifs >= adminMax) {
                throw new DemandeAccessIntrouvableException("Accès ADMIN refusé sur " + serveur.getNom() + " : "
                        + adminsActifs + " administrateur(s) actif(s), maximum " + adminMax + ".");
            }
        }

        // Toutes les règles sont respectées : nouvelle demande EN_ATTENTE, datée d'aujourd'hui
        demande.setId(null);                          // INSERT
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setDateDemande(LocalDate.now());
        return demandeAccessRepository.save(demande);
    }
}