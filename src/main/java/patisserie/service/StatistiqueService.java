package patisserie.service;

import patisserie.model.Client;
import patisserie.model.Commande;
import patisserie.model.Produit;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * StatistiqueService = toutes les statistiques de la pâtisserie, écrites avec l'API STREAM.
 *
 * RAPPEL : un stream est une "chaîne" de traitements sur une collection :
 *
 *     liste.stream()  ->  opérations INTERMÉDIAIRES  ->  UNE opération TERMINALE
 *
 *  - INTERMÉDIAIRE : renvoie un nouveau stream (filter, map, sorted...). Rien ne se passe
 *    tant qu'il n'y a pas d'opération terminale.
 *  - TERMINALE : ferme le stream et donne un résultat (count, collect, sum...).
 *
 * L'enseignant demande au moins 6 intermédiaires DIFFÉRENTES et 6 terminales DIFFÉRENTES.
 * Dans ce fichier, chaque opération est marquée [I] (intermédiaire) ou [T] (terminale) :
 *
 *   INTERMÉDIAIRES (9) : filter, map, sorted, distinct, limit, skip, mapToDouble, flatMap, peek
 *   TERMINALES    (12) : forEach, collect, count, sum, average, max, min,
 *                        anyMatch, allMatch, noneMatch, findFirst, reduce
 */
public class StatistiqueService {

    // 1) Noms des produits disponibles, triés de A à Z
    public List<String> nomsProduitsDisponibles(List<Produit> produits) {
        return produits.stream()
                .filter(p -> p.verifierDisponibilite()) // [I] filter : garde seulement les produits disponibles
                .map(p -> p.getNom())                    // [I] map : transforme chaque Produit en son nom (String)
                .sorted()                                // [I] sorted : tri alphabétique
                .collect(Collectors.toList());           // [T] collect : range le résultat dans une List
    }

    // 2) Les 3 produits les plus chers
    public List<Produit> top3PlusChers(List<Produit> produits) {
        return produits.stream()
                .sorted(Comparator.comparingDouble(Produit::getPrix).reversed()) // [I] sorted avec un comparateur (du + cher au - cher)
                .limit(3)                                                       // [I] limit : garde seulement les 3 premiers
                .collect(Collectors.toList());                                  // [T] collect
    }

    // 3) Tous les produits SAUF les 2 moins chers
    public List<Produit> sansLes2MoinsChers(List<Produit> produits) {
        return produits.stream()
                .sorted(Comparator.comparingDouble(Produit::getPrix)) // [I] sorted : du - cher au + cher
                .skip(2)                                              // [I] skip : saute les 2 premiers
                .collect(Collectors.toList());                        // [T] collect
    }

    // 4) Les catégories différentes, sans doublon
    public List<String> categoriesDistinctes(List<Produit> produits) {
        return produits.stream()
                .map(p -> p.getCategorie().nom()) // [I] map : produit -> nom de sa catégorie
                .distinct()                       // [I] distinct : enlève les doublons (utilise equals)
                .collect(Collectors.toList());    // [T] collect
    }

    // 5) Nombre de produits en rupture de stock (stock = 0)
    public long nombreProduitsEnRupture(List<Produit> produits) {
        return produits.stream()
                .filter(p -> p.getQuantiteStock() == 0) // [I] filter
                .count();                               // [T] count : compte les éléments
    }

    // 6) Valeur totale du stock (prix x quantité pour chaque produit, puis on additionne)
    public double valeurTotaleStock(List<Produit> produits) {
        return produits.stream()
                .mapToDouble(p -> p.getPrix() * p.getQuantiteStock()) // [I] mapToDouble : produit -> nombre décimal
                .sum();                                               // [T] sum : additionne tout
    }

    // 7) Prix moyen des produits
    public double prixMoyen(List<Produit> produits) {
        return produits.stream()
                .mapToDouble(p -> p.getPrix()) // [I] mapToDouble
                .average()                     // [T] average : moyenne (renvoie un OptionalDouble)
                .orElse(0);                    // si la liste est vide, on renvoie 0
    }

    // 8) Le produit le plus cher (Optional = "il y a peut-être une valeur, peut-être pas")
    public Optional<Produit> produitLePlusCher(List<Produit> produits) {
        return produits.stream()
                .max(Comparator.comparingDouble(Produit::getPrix)); // [T] max
    }

    // 9) Le produit le moins cher
    public Optional<Produit> produitLeMoinsCher(List<Produit> produits) {
        return produits.stream()
                .min(Comparator.comparingDouble(Produit::getPrix)); // [T] min
    }

    // 10) Existe-t-il au moins un produit plus cher que "prix" ?
    public boolean existeProduitPlusCherQue(List<Produit> produits, double prix) {
        return produits.stream()
                .anyMatch(p -> p.getPrix() > prix); // [T] anyMatch : vrai si AU MOINS UN respecte la condition
    }

    // 11) Tous les produits sont-ils en stock ?
    public boolean tousEnStock(List<Produit> produits) {
        return produits.stream()
                .allMatch(p -> p.getQuantiteStock() > 0); // [T] allMatch : vrai si TOUS respectent la condition
    }

    // 12) Aucun produit n'est gratuit ?
    public boolean aucunProduitGratuit(List<Produit> produits) {
        return produits.stream()
                .noneMatch(p -> p.getPrix() == 0); // [T] noneMatch : vrai si AUCUN ne respecte la condition
    }

    // 13) Le premier produit d'une catégorie donnée
    public Optional<Produit> premierDeLaCategorie(List<Produit> produits, String categorie) {
        return produits.stream()
                .filter(p -> p.getCategorie().nom().equalsIgnoreCase(categorie)) // [I] filter
                .findFirst();                                                   // [T] findFirst
    }

    // 14) Chiffre d'affaires des commandes payées, avec reduce
    public double chiffreAffaires(List<Commande> commandes) {
        return commandes.stream()
                .filter(c -> c.getStatut().equals("PAYEE")) // [I] filter
                .map(c -> c.calculerTotal())                // [I] map : commande -> son total
                .reduce(0.0, (a, b) -> a + b);              // [T] reduce : on part de 0 et on additionne
    }

    // 15) flatMap : la liste de TOUS les produits achetés par TOUS les clients (sans doublon)
    public List<String> produitsAchetes(List<Client> clients) {
        return clients.stream()
                .flatMap(client -> client.getCommandes().stream()) // [I] flatMap : chaque client -> ses commandes (tout est mis à plat)
                .flatMap(commande -> commande.getLignes().stream()) // [I] flatMap : chaque commande -> ses lignes
                .map(ligne -> ligne.getProduit().getNom())         // [I] map
                .distinct()                                        // [I] distinct
                .collect(Collectors.toList());                     // [T] collect
    }

    // 16) Nombre de produits par catégorie -> Map<catégorie, nombre>
    public Map<String, Long> nombreParCategorie(List<Produit> produits) {
        return produits.stream()
                .collect(Collectors.groupingBy(p -> p.getCategorie().nom(), Collectors.counting())); // [T] collect(groupingBy) = comme GROUP BY en SQL
    }

    // 17) peek + forEach : afficher les produits à refaire (stock < 5)
    public void afficherProduitsARefaire(List<Produit> produits) {
        produits.stream()
                .filter(p -> p.getQuantiteStock() < 5)                    // [I] filter
                .peek(p -> System.out.print("  [à refaire] "))            // [I] peek : "regarde" chaque élément sans le modifier
                .forEach(p -> System.out.println(p.getNom() + " (stock " + p.getQuantiteStock() + ")")); // [T] forEach : action sur chaque élément
    }
}
