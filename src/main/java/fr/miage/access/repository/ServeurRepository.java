package fr.miage.access.repository;

import fr.miage.access.model.Environnement;
import fr.miage.access.model.Serveur;
import fr.miage.access.model.StatutServeur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
public interface ServeurRepository extends JpaRepository<Serveur, Long> {
    // Requête dérivée du nom (modèle : findByAuteur du prof, findByLieu de la slide 18)
    // → SELECT * FROM serveur WHERE environnement = ?1
    // Sert à : la moyenne des demandes par serveur, GROUPÉE PAR ENVIRONNEMENT (Q2.4)
    List<Serveur> findByEnvironnement(Environnement environnement);

    // Recherche multi critère
    @Query("""
            SELECT s FROM Serveur s
            WHERE (:environnement IS NULL OR s.environnement = :environnement)
              AND (:statut IS NULL OR s.statut = :statut)
              AND (:ip IS NULL OR s.adresseIp LIKE concat('%', :ip, '%'))
            ORDER BY s.nom
            """)
    List<Serveur> rechercher(@Param("environnement") Environnement environnement,
                             @Param("statut") StatutServeur statut,
                             @Param("ip") String ip);
}
