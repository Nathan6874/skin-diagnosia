-- Données initiales

INSERT INTO categories_produits (nom, description, ordre_affichage) VALUES
('Nettoyant', 'Nettoyants visage', 1),
('Sérum', 'Sérums concentrés', 2),
('Crème hydratante', 'Crèmes et hydratants', 3),
('Protection solaire', 'Crèmes solaires et SPF', 4),
('Masque', 'Masques visage', 5),
('Contour des yeux', 'Soins contour des yeux', 6),
('Exfoliant', 'Exfoliants et gommages', 7),
('Tonique', 'Lotions toniques', 8);

INSERT INTO tags_produits (nom, probleme_peau_associe) VALUES
('anti-acné', 'acne'),
('anti-rides', 'rides'),
('anti-cernes', 'cernes'),
('anti-pores', 'pores_dilates'),
('anti-taches', 'taches_pigmentaires'),
('hydratant', 'peau_seche'),
('matifiant', 'peau_grasse'),
('anti-rougeurs', 'rougeurs'),
('eclat', 'teint_terne'),
('fermete', 'relachement_cutane'),
('peau_sensible', 'peau_sensible'),
('anti-imperfections', 'imperfections');

INSERT INTO plans_abonnement (nom, description, prix_mensuel, prix_annuel, nombre_produits_max, analyses_par_mois, commission_pourcent) VALUES
('Starter', 'Plan de démarrage', 29.00, 290.00, 10, 500, 15.00),
('Business', 'Plan professionnel', 79.00, 790.00, 50, 2500, 10.00),
('Premium', 'Plan illimité', 199.00, 1990.00, 999999, 999999, 5.00);

-- Super admin par défaut (mot de passe: Admin123!)
INSERT INTO utilisateurs (nom_complet, email, mot_de_passe, role, email_verifie, actif)
VALUES ('Super Admin', 'admin@skindiagnosia.com',
        '$2b$10$iUGO7D1MNNw/kcLtbtQEl.ku/imUg2bJWYQkjjQ1.e3rjqXCZCYBK',
        'ROLE_ADMIN', TRUE, TRUE);
