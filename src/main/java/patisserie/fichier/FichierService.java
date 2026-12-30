package patisserie.fichier;

import patisserie.model.Commande;
import patisserie.model.Produit;

import java.io.*;                 // flux d'octets, flux de caractères, sérialisation
import java.nio.file.Files;       // NIO.2 : méthodes pour lire / écrire des fichiers
import java.nio.file.Path;        // NIO.2 : l'adresse d'un fichier
import java.util.ArrayList;
import java.util.List;

/**
 * FichierService = tout ce qui concerne les FICHIERS (module I/O du syllabus).
 *
 * On montre 4 façons de travailler avec les fichiers :
 *   1) Flux de CARACTÈRES : BufferedWriter / FileWriter   -> ticket de caisse (.txt)
 *   2) Flux d'OCTETS      : FileInputStream / FileOutputStream -> copie de sauvegarde
 *   3) API NIO.2          : Path + Files                   -> export CSV et lecture
 *   4) SÉRIALISATION      : ObjectOutputStream / ObjectInputStream -> sauvegarde des produits (.ser)
 *
 * Tous les fichiers sont créés dans le dossier "donnees" (à côté du projet).
 */
public class FichierService {

    private final Path dossier; // le dossier où on range les fichiers

    public FichierService(String nomDossier) throws IOException {
        this.dossier = Path.of(nomDossier);
        Files.createDirectories(dossier); // crée le dossier s'il n'existe pas encore
    }

    public Path getDossier() {
        return dossier;
    }

    // ------------------------------------------------------------------
    // 1) FLUX DE CARACTÈRES : écrire un ticket de caisse en texte
    // ------------------------------------------------------------------
    public Path ecrireTicket(Commande commande) throws IOException {
        Path fichier = dossier.resolve("ticket-commande-" + commande.getId() + ".txt");

        // "try-with-resources" : le fichier est FERMÉ automatiquement à la fin, même en cas d'erreur
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichier.toFile()))) {
            writer.write("===== PÂTISSERIE ALLADA =====");
            writer.newLine();
            writer.write("Commande n° " + commande.getId() + " du " + commande.getDateCommande());
            writer.newLine();
            writer.write("Client : " + commande.getClient().getPrenom() + " " + commande.getClient().getNom());
            writer.newLine();
            for (Commande.LigneCommande ligne : commande.getLignes()) {
                writer.write("  " + ligne.getQuantite() + " x " + ligne.getProduit().getNom()
                        + " = " + ligne.getSousTotal() + " DH");
                writer.newLine();
            }
            writer.write("TOTAL HT  : " + commande.calculerTotal() + " DH");
            writer.newLine();
            writer.write("TOTAL TTC : " + commande.calculerTotalTTC() + " DH");
            writer.newLine();
        }
        return fichier;
    }

    // ------------------------------------------------------------------
    // 2) FLUX D'OCTETS : copier un fichier octet par octet (copie de sauvegarde)
    // ------------------------------------------------------------------
    public Path copierFichier(Path source, String nomCopie) throws IOException {
        Path destination = dossier.resolve(nomCopie);
        try (FileInputStream in = new FileInputStream(source.toFile());
             FileOutputStream out = new FileOutputStream(destination.toFile())) {
            byte[] tampon = new byte[1024]; // on lit par paquets de 1024 octets
            int nbLus;
            // read() renvoie le nombre d'octets lus, ou -1 quand le fichier est fini
            while ((nbLus = in.read(tampon)) != -1) {
                out.write(tampon, 0, nbLus);
            }
        }
        return destination;
    }

    // ------------------------------------------------------------------
    // 3) API NIO.2 : exporter les produits en CSV puis relire le fichier
    // ------------------------------------------------------------------
    public Path exporterProduitsCSV(List<Produit> produits) throws IOException {
        Path fichier = dossier.resolve("produits.csv");
        List<String> lignes = new ArrayList<>();
        lignes.add("id;type;nom;prix;stock;categorie"); // ligne d'en-tête
        for (Produit p : produits) {
            lignes.add(p.getId() + ";" + p.getType() + ";" + p.getNom() + ";" + p.getPrix()
                    + ";" + p.getQuantiteStock() + ";" + p.getCategorie().nom());
        }
        Files.write(fichier, lignes); // écrit toutes les lignes d'un coup (crée ou remplace le fichier)
        return fichier;
    }

    public List<String> lireFichier(Path fichier) throws IOException {
        return Files.readAllLines(fichier); // une ligne du fichier = un élément de la liste
    }

    // ------------------------------------------------------------------
    // 4) SÉRIALISATION : sauvegarder la liste des produits dans un fichier binaire .ser
    // ------------------------------------------------------------------
    public Path sauvegarderProduits(List<Produit> produits) throws IOException {
        Path fichier = dossier.resolve("produits.ser");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier.toFile()))) {
            // On transforme la liste en ArrayList (qui est Serializable) puis on écrit l'objet entier
            out.writeObject(new ArrayList<>(produits));
        }
        return fichier;
    }

    // Recharge les produits. ATTENTION : l'attribut "transient" recette vaudra null !
    @SuppressWarnings("unchecked") // on sait que le fichier contient une List<Produit>
    public List<Produit> chargerProduits() throws IOException, ClassNotFoundException {
        Path fichier = dossier.resolve("produits.ser");
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier.toFile()))) {
            return (List<Produit>) in.readObject(); // readObject renvoie un Object -> on le "caste"
        }
    }
}
