-- Skin Diagnosia - Schéma initial

CREATE TABLE utilisateurs (
    id                  BIGSERIAL PRIMARY KEY,
    nom_complet         VARCHAR(150) NOT NULL,
    email               VARCHAR(255) NOT NULL UNIQUE,
    mot_de_passe        VARCHAR(255) NOT NULL,
    telephone           VARCHAR(20),
    role                VARCHAR(20) NOT NULL CHECK (role IN ('ROLE_ADMIN', 'ROLE_MARQUE', 'ROLE_USER')),
    photo_profil        VARCHAR(500),
    email_verifie       BOOLEAN DEFAULT FALSE,
    actif               BOOLEAN DEFAULT TRUE,
    date_inscription    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    derniere_connexion  TIMESTAMP,
    marque_id           BIGINT,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_utilisateurs_email ON utilisateurs(email);
CREATE INDEX idx_utilisateurs_role ON utilisateurs(role);

CREATE TABLE marques (
    id                  BIGSERIAL PRIMARY KEY,
    utilisateur_id      BIGINT NOT NULL UNIQUE REFERENCES utilisateurs(id) ON DELETE CASCADE,
    nom_marque          VARCHAR(200) NOT NULL,
    description         TEXT,
    logo_url            VARCHAR(500),
    site_web            VARCHAR(500),
    instagram           VARCHAR(200),
    facebook            VARCHAR(200),
    adresse             VARCHAR(500),
    ville               VARCHAR(100),
    pays                VARCHAR(100),
    valide_par_admin    BOOLEAN DEFAULT FALSE,
    date_validation     TIMESTAMP,
    commentaire_admin   TEXT,
    stripe_customer_id  VARCHAR(100),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE utilisateurs ADD CONSTRAINT fk_utilisateurs_marque
    FOREIGN KEY (marque_id) REFERENCES marques(id);

CREATE INDEX idx_marques_nom ON marques(nom_marque);
CREATE INDEX idx_marques_valide ON marques(valide_par_admin);

CREATE TABLE plans_abonnement (
    id                  BIGSERIAL PRIMARY KEY,
    nom                 VARCHAR(100) NOT NULL,
    description         TEXT,
    prix_mensuel        DECIMAL(10,2) NOT NULL,
    prix_annuel         DECIMAL(10,2),
    nombre_produits_max INTEGER NOT NULL,
    analyses_par_mois   INTEGER NOT NULL,
    commission_pourcent DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    actif               BOOLEAN DEFAULT TRUE,
    stripe_price_id_mensuel  VARCHAR(100),
    stripe_price_id_annuel   VARCHAR(100),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE abonnements (
    id                  BIGSERIAL PRIMARY KEY,
    marque_id           BIGINT NOT NULL REFERENCES marques(id) ON DELETE CASCADE,
    plan_id             BIGINT NOT NULL REFERENCES plans_abonnement(id),
    statut              VARCHAR(20) NOT NULL CHECK (statut IN ('ACTIF', 'INACTIF', 'ANNULE', 'EXPIRE')),
    date_debut          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_fin            TIMESTAMP,
    renouvellement_auto BOOLEAN DEFAULT TRUE,
    stripe_subscription_id VARCHAR(100),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_abonnements_marque ON abonnements(marque_id);
CREATE INDEX idx_abonnements_statut ON abonnements(statut);

CREATE TABLE categories_produits (
    id                  BIGSERIAL PRIMARY KEY,
    nom                 VARCHAR(100) NOT NULL UNIQUE,
    description         TEXT,
    ordre_affichage     INTEGER DEFAULT 0,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tags_produits (
    id                  BIGSERIAL PRIMARY KEY,
    nom                 VARCHAR(100) NOT NULL UNIQUE,
    probleme_peau_associe VARCHAR(100),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE produits (
    id                  BIGSERIAL PRIMARY KEY,
    marque_id           BIGINT NOT NULL REFERENCES marques(id) ON DELETE CASCADE,
    categorie_id        BIGINT REFERENCES categories_produits(id),
    nom                 VARCHAR(300) NOT NULL,
    description         TEXT,
    prix                DECIMAL(10,2) NOT NULL,
    devise              VARCHAR(3) DEFAULT 'EUR',
    prix_promo          DECIMAL(10,2),
    stock               INTEGER DEFAULT 0,
    image_principale    VARCHAR(500),
    image_2             VARCHAR(500),
    image_3             VARCHAR(500),
    lien_achat_externe  VARCHAR(1000),
    achetable_sur_plateforme BOOLEAN DEFAULT FALSE,
    type_peau_cible     VARCHAR(50),
    age_min             INTEGER,
    age_max             INTEGER,
    ingredients         TEXT,
    mode_emploi         TEXT,
    contenance_ml       INTEGER,
    actif               BOOLEAN DEFAULT TRUE,
    approuve_par_admin  BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_produits_marque ON produits(marque_id);
CREATE INDEX idx_produits_categorie ON produits(categorie_id);
CREATE INDEX idx_produits_actif ON produits(actif, approuve_par_admin);

CREATE TABLE produit_tags (
    id          BIGSERIAL PRIMARY KEY,
    produit_id  BIGINT NOT NULL REFERENCES produits(id) ON DELETE CASCADE,
    tag_id      BIGINT NOT NULL REFERENCES tags_produits(id) ON DELETE CASCADE,
    UNIQUE(produit_id, tag_id)
);

CREATE INDEX idx_produit_tags_produit ON produit_tags(produit_id);
CREATE INDEX idx_produit_tags_tag ON produit_tags(tag_id);

CREATE TABLE analyses_peau (
    id                  BIGSERIAL PRIMARY KEY,
    utilisateur_id      BIGINT NOT NULL REFERENCES utilisateurs(id) ON DELETE CASCADE,
    photo_url           VARCHAR(500),
    date_analyse        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    age_declare         INTEGER,
    type_peau_declare   VARCHAR(50),
    preoccupations      TEXT,
    score_acne          DECIMAL(5,4),
    score_rides         DECIMAL(5,4),
    score_cernes        DECIMAL(5,4),
    score_pores         DECIMAL(5,4),
    score_taches        DECIMAL(5,4),
    score_rougeurs      DECIMAL(5,4),
    score_teint_terne   DECIMAL(5,4),
    score_global        DECIMAL(5,4),
    resultat_brut_ia    JSONB,
    conseils            TEXT,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_analyses_utilisateur ON analyses_peau(utilisateur_id);
CREATE INDEX idx_analyses_date ON analyses_peau(date_analyse);

CREATE TABLE recommandations_produits (
    id                  BIGSERIAL PRIMARY KEY,
    analyse_id          BIGINT NOT NULL REFERENCES analyses_peau(id) ON DELETE CASCADE,
    produit_id          BIGINT NOT NULL REFERENCES produits(id) ON DELETE CASCADE,
    marque_id           BIGINT NOT NULL REFERENCES marques(id),
    score_match         DECIMAL(5,4) NOT NULL,
    raison              VARCHAR(500),
    a_ete_vu            BOOLEAN DEFAULT FALSE,
    a_ete_clique        BOOLEAN DEFAULT FALSE,
    date_affichage      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_clic           TIMESTAMP,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reco_analyse ON recommandations_produits(analyse_id);
CREATE INDEX idx_reco_produit ON recommandations_produits(produit_id);
CREATE INDEX idx_reco_marque ON recommandations_produits(marque_id);

CREATE TABLE commandes (
    id                  BIGSERIAL PRIMARY KEY,
    utilisateur_id      BIGINT NOT NULL REFERENCES utilisateurs(id),
    recommandation_id   BIGINT REFERENCES recommandations_produits(id),
    produit_id          BIGINT NOT NULL REFERENCES produits(id),
    marque_id           BIGINT NOT NULL REFERENCES marques(id),
    quantite            INTEGER DEFAULT 1,
    prix_unitaire       DECIMAL(10,2) NOT NULL,
    prix_total          DECIMAL(10,2) NOT NULL,
    commission_plateforme DECIMAL(10,2) NOT NULL,
    commission_pourcent  DECIMAL(5,2) NOT NULL,
    statut              VARCHAR(30) DEFAULT 'EN_ATTENTE' CHECK (
        statut IN ('EN_ATTENTE', 'PAYEE', 'EXPEDIEE', 'LIVREE', 'ANNULEE', 'REMBOURSEE')
    ),
    est_achat_externe   BOOLEAN DEFAULT FALSE,
    lien_externe_clique VARCHAR(1000),
    date_commande       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_paiement       TIMESTAMP,
    date_expedition     TIMESTAMP,
    date_livraison      TIMESTAMP,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_commandes_utilisateur ON commandes(utilisateur_id);
CREATE INDEX idx_commandes_marque ON commandes(marque_id);
CREATE INDEX idx_commandes_date ON commandes(date_commande);

CREATE TABLE paiements (
    id                      BIGSERIAL PRIMARY KEY,
    type_paiement           VARCHAR(30) NOT NULL CHECK (type_paiement IN ('ABONNEMENT', 'COMMISSION', 'REBOURSEMENT')),
    payeur_id               BIGINT REFERENCES utilisateurs(id),
    beneficiaire_id         BIGINT REFERENCES utilisateurs(id),
    marque_id               BIGINT REFERENCES marques(id),
    abonnement_id           BIGINT REFERENCES abonnements(id),
    commande_id             BIGINT REFERENCES commandes(id),
    montant                 DECIMAL(10,2) NOT NULL,
    devise                  VARCHAR(3) DEFAULT 'EUR',
    stripe_payment_intent_id VARCHAR(100),
    stripe_invoice_id       VARCHAR(100),
    statut_paiement         VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE' CHECK (
        statut_paiement IN ('EN_ATTENTE', 'REUSSI', 'ECHOUE', 'REMBOURSE')
    ),
    date_paiement           TIMESTAMP,
    created_at              TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_paiements_marque ON paiements(marque_id);
CREATE INDEX idx_paiements_date ON paiements(date_paiement);

CREATE TABLE notifications (
    id                  BIGSERIAL PRIMARY KEY,
    utilisateur_id      BIGINT NOT NULL REFERENCES utilisateurs(id) ON DELETE CASCADE,
    type                VARCHAR(50) NOT NULL,
    titre               VARCHAR(300) NOT NULL,
    message             TEXT,
    lu                  BOOLEAN DEFAULT FALSE,
    date_creation       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_lecture        TIMESTAMP
);

CREATE INDEX idx_notifications_utilisateur ON notifications(utilisateur_id, lu);

CREATE TABLE audit_logs (
    id              BIGSERIAL PRIMARY KEY,
    utilisateur_id  BIGINT REFERENCES utilisateurs(id),
    action          VARCHAR(100) NOT NULL,
    entite          VARCHAR(50),
    entite_id       BIGINT,
    details         JSONB,
    ip_address      VARCHAR(50),
    user_agent      TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_utilisateur ON audit_logs(utilisateur_id);
CREATE INDEX idx_audit_date ON audit_logs(created_at);

CREATE TABLE tokens_invalides (
    id              BIGSERIAL PRIMARY KEY,
    token           VARCHAR(500) NOT NULL,
    date_expiration TIMESTAMP NOT NULL,
    date_revocation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tokens_invalides_token ON tokens_invalides(token);
