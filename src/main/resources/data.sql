-- Exécuté au démarrage APRÈS la création des tables (spring.jpa.defer-datasource-initialization=true)
INSERT INTO serveur (nom, adresse_ip, environnement, systeme_exploitation, statut, date_mise_en_service)
VALUES ('srv-web-01', '192.168.1.10', 'PROD', 'Ubuntu 24.04', 'ACTIF', '2023-05-10');
INSERT INTO serveur (nom, adresse_ip, environnement, systeme_exploitation, statut, date_mise_en_service)
VALUES ('srv-db-01', '192.168.1.20', 'PROD', 'Debian 12', 'MAINTENANCE', '2022-11-02');
INSERT INTO serveur (nom, adresse_ip, environnement, systeme_exploitation, statut, date_mise_en_service)
VALUES ('srv-test-01', '10.0.0.5', 'DEV', 'Windows Server 2022', 'ACTIF', '2026-11-01');
INSERT INTO serveur (nom, adresse_ip, environnement, systeme_exploitation, statut, date_mise_en_service)
VALUES ('srv-preprod-01', '10.0.1.5', 'STAGING', 'Rocky Linux 9', 'HORS_LIGNE', '2025-01-15');

INSERT INTO demande_access (nom_demandeur, email, serveur_id, niveau_acces, date_demande, statut)
VALUES ('Alice Martin', 'alice@miage.fr', 1, 'ADMIN', '2026-10-01', 'APPROUVEE');
INSERT INTO demande_access (nom_demandeur, email, serveur_id, niveau_acces, date_demande, statut)
VALUES ('Bob Durand', 'bob@miage.fr', 1, 'LECTURE', '2026-10-05', 'EN_ATTENTE');
INSERT INTO demande_access (nom_demandeur, email, serveur_id, niveau_acces, date_demande, statut)
VALUES ('Chloé Petit', 'chloe@miage.fr', 3, 'ECRITURE', '2026-11-02', 'APPROUVEE');
