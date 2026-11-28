package fr.miage.access.web;
import fr.miage.access.model.*;
import fr.miage.access.service.DemandeAccessIntrouvableException;
import fr.miage.access.service.DemandeAccessService;
import fr.miage.access.service.ServeurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/serveurs")
public class ServeurController {

    private final ServeurService serveurService;
    private final DemandeAccessService demandeAccessService;
    // Q2.10 : valeur de serveur.mise.en.service.min (application.properties)
    @Value("${serveur.mise.en.service.min}")
    private int minAnciennete;
    public ServeurController(ServeurService serveurService, DemandeAccessService demandeAccessService) {
        this.serveurService = serveurService;
        this.demandeAccessService = demandeAccessService;
    }

    // GET /serveurs?environnement=PROD&statut=ACTIF&ip=192.168
    // Q2.8 : recherche multi-critère (modèle : LivreController.liste du prof, branche 07)
    // GET /serveurs?environnement=…&statut=…&ip=…   (Q2.8 + Q2.9)
    @GetMapping
    public String liste(@RequestParam(required = false) Environnement environnement,
                        @RequestParam(required = false) StatutServeur statut,
                        @RequestParam(required = false) String ip,
                        @RequestParam(required = false) Boolean reset, // bouton "Réinitialiser"
                        HttpSession session,                           // fourni par Spring (cours séance 1, slide 23)
                        Model model) {

        // "Réinitialiser" : on oublie le filtre mémorisé
        if (Boolean.TRUE.equals(reset)) {
            session.removeAttribute("dernierEnvironnement");
        }

        // Q2.9 : mémoriser / réutiliser le dernier environnement
        if (environnement != null) {
            session.setAttribute("dernierEnvironnement", environnement);                   // choisi → on le RANGE
        } else {
            environnement = (Environnement) session.getAttribute("dernierEnvironnement"); // pas choisi → on le REPREND
        }

        model.addAttribute("serveurs", serveurService.rechercher(environnement, statut, ip));
        model.addAttribute("moyennes", serveurService.moyenneDemandesParServeurParEnvironnement());
        model.addAttribute("environnements", Environnement.values());
        model.addAttribute("statuts", StatutServeur.values());
        model.addAttribute("environnement", environnement); // → le <select> affiche le dernier environnement
        model.addAttribute("statut", statut);
        model.addAttribute("ip", ip);
        model.addAttribute("minAnciennete", minAnciennete);
        return "serveurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("serveur", new Serveur());
        model.addAttribute("environnements", Environnement.values());
        model.addAttribute("statuts", StatutServeur.values());
        return "serveurs/formulaire";
    }

    @PostMapping
    public String ajouter(@ModelAttribute("serveur") Serveur serveur, RedirectAttributes redirection) {
        serveurService.ajouter(serveur);
        redirection.addFlashAttribute("message", "Serveur ajouté.");
        return "redirect:/serveurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable("id") Long id, RedirectAttributes redirection) {
        serveurService.supprimer(id);
        redirection.addFlashAttribute("message", "Serveur supprimé.");
        return "redirect:/serveurs";
    }
    // GET /serveurs/{id}/demande → formulaire de demande d'accès POUR CE serveur
    // (modèle : LivreController.modifier, qui charge un objet existant par son id)
    @GetMapping("/{id}/demande")
    public String nouvelleDemande(@PathVariable("id") Long id, Model model) {
        DemandeAccess demande = new DemandeAccess();
        demande.setServeurId(id);                                   // serveur cible = la ligne cliquée
        model.addAttribute("serveur", serveurService.trouver(id));  // pour afficher son nom (404 si absent)
        model.addAttribute("demande", demande);                     // objet relié au formulaire
        model.addAttribute("niveaux", NiveauAcces.values());        // choix : LECTURE, ECRITURE, ADMIN
        return "demandes/formulaire";                               // → templates/demandes/formulaire.html
    }
    @PostMapping("/{id}/demande")
    public String soumettreDemande(@PathVariable("id") Long id,
                                   @ModelAttribute("demande") DemandeAccess demande,
                                   RedirectAttributes redirection) {
        demande.setServeurId(id); // l'id vient de l'URL (fiable)
        try {
            demandeAccessService.soumettre(demande);
            redirection.addFlashAttribute("message", "Demande d'accès envoyée (en attente).");
        } catch (DemandeAccessIntrouvableException e) {
            // Règle métier violée : on affiche le message écrit dans le service
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/serveurs";
    }
}
