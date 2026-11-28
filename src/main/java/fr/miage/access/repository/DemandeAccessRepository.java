package fr.miage.access.repository;

import fr.miage.access.model.DemandeAccess;
import fr.miage.access.model.NiveauAcces;
import fr.miage.access.model.Serveur;
import fr.miage.access.model.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeAccessRepository extends JpaRepository<DemandeAccess, Long> {
    // Q2.4 « nombre moyen de demandes PAR SERVEUR » → nombre de demandes d'un serveur
    long countByServeurId(Long serveurId);

    // Q2.4 « nombre d'administrateurs ACTIFS sur ce serveur » → serveur + ADMIN + APPROUVEE
    long countByServeurIdAndNiveauAccesAndStatut(Long serveurId, NiveauAcces niveauAcces, StatutDemande statut);

    // Q2.4 « doublon » → cet email a-t-il déjà une demande avec ce statut sur ce serveur ?
    boolean existsByEmailAndServeurIdAndStatut(String email, Long serveurId, StatutDemande statut);
}
