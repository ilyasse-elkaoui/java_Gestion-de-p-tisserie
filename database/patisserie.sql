-- =====================================================================
--  Base de données de la pâtisserie (MySQL / XAMPP)
--
--  Ce script est OPTIONNEL : l'application crée automatiquement la base
--  "patisserie" et les tables au premier accès (menu 7).
--  Il sert à comprendre la structure, ou à tout recréer depuis phpMyAdmin
--  (onglet SQL -> coller ce script -> Exécuter).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS patisserie;
USE patisserie;

-- Table des produits (Gâteau, Viennoiserie ou Chocolat)
-- detail_texte / detail_nombre :
--   Gâteau       -> saveur        / nombre de parts
--   Viennoiserie -> type de pâte  / 0
--   Chocolat     -> ''            / pourcentage de cacao
CREATE TABLE IF NOT EXISTS produit (
    id              INT PRIMARY KEY,
    type_produit    VARCHAR(20)  NOT NULL,
    nom             VARCHAR(100) NOT NULL,
    prix            DOUBLE       NOT NULL,
    stock           INT          NOT NULL,
    date_expiration DATE         NOT NULL,
    categorie       VARCHAR(50)  NOT NULL,
    detail_texte    VARCHAR(50),
    detail_nombre   DOUBLE
);

-- Table des commandes
CREATE TABLE IF NOT EXISTS commande (
    id            INT PRIMARY KEY,
    client_nom    VARCHAR(100) NOT NULL,
    date_commande DATE         NOT NULL,
    statut        VARCHAR(20)  NOT NULL,
    total         DOUBLE       NOT NULL
);

-- Table des lignes de commande (une ligne = un produit + une quantité)
CREATE TABLE IF NOT EXISTS ligne_commande (
    commande_id   INT    NOT NULL,
    produit_id    INT    NOT NULL,
    quantite      INT    NOT NULL,
    prix_unitaire DOUBLE NOT NULL
);

-- Quelques requêtes pour vérifier après avoir utilisé le menu 7 :
-- SELECT * FROM produit;
-- SELECT * FROM commande;
-- SELECT c.id, c.client_nom, l.quantite, p.nom
--   FROM commande c JOIN ligne_commande l ON l.commande_id = c.id
--                   JOIN produit p ON p.id = l.produit_id;
