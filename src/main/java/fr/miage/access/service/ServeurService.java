package fr.miage.access.service;

import fr.miage.access.model.Environnement;
import fr.miage.access.model.Serveur;
import fr.miage.access.model.StatutServeur;
import fr.miage.access.repository.DemandeAccessRepository;
import fr.miage.access.repository.ServeurRepository;
import fr.miage.access.repository.ServeurRepository;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ServeurService {

    private final ServeurRepository serveurRepository;
    private final DemandeAccessRepository demandeAccessRepository;
    public ServeurService(ServeurRepository serveurRepository, DemandeAccessRepository demandeAccessRepository) {
        this.serveurRepository = serveurRepository;
        this.demandeAccessRepository = demandeAccessRepository;
    }

    public List<Serveur> lister() {
        return serveurRepository.findAll();
    }

    public Serveur trouver(Long id) {
        return serveurRepository.findById(id)
                .orElseThrow(() -> new ServeurIntrouvableException(id));
    }

    public Serveur ajouter(Serveur Serveur) {
        Serveur.setId(null);
        return serveurRepository.save(Serveur);
    }

    public Serveur modifier(Long id, Serveur Serveur) {
        if (!serveurRepository.existsById(id)) {
            throw new ServeurIntrouvableException(id);
        }
        Serveur.setId(id);
        return serveurRepository.save(Serveur);
    }

    public void supprimer(Long id) {
        if (!serveurRepository.existsById(id)) {
            throw new ServeurIntrouvableException(id);
        }
        serveurRepository.deleteById(id);
    }
    // Q2.8 : recherche multi-critère (modèle : LivreService.rechercher du prof, branche 07)
    // Chaque critère est optionnel : null = "ne pas filtrer sur ce critère"
    public List<Serveur> rechercher(Environnement environnement, StatutServeur statut, String ip) {
        // Cas "vide" : une IP "" ou "   " est traitée comme ABSENTE (null), comme le fait le prof avec isBlank()
        String ipCritere = (ip == null || ip.isBlank()) ? null : ip.trim();
        // environnement et statut : déjà null s'ils ne sont pas choisis (conversion automatique de Spring)
        return serveurRepository.rechercher(environnement, statut, ipCritere);
    }
    // ===== Q2.4 : nombre MOYEN de demandes PAR SERVEUR, GROUPÉ PAR ENVIRONNEMENT =====
    // moyenne(env) = total des demandes des serveurs de env / nombre de serveurs de env
    public Map<Environnement, Double> moyenneDemandesParServeurParEnvironnement() {
        Map<Environnement, Double> resultat = new EnumMap<>(Environnement.class); // Map dont les clés sont les valeurs de l'enum

        for (Environnement env : Environnement.values()) {                     // DEV, STAGING, PROD
            List<Serveur> serveurs = serveurRepository.findByEnvironnement(env); // étape 2
            if (serveurs.isEmpty()) {
                continue; // aucun serveur : pas de moyenne (évite une division par 0)
            }
            long totalDemandes = 0;
            for (Serveur serveur : serveurs) {
                totalDemandes += demandeAccessRepository.countByServeurId(serveur.getId()); // étape 3
            }
            resultat.put(env, (double) totalDemandes / serveurs.size()); // (double) : sinon division entière
        }
        return resultat;
    } 
}

