package patisserie.thread;

import patisserie.model.Produit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ThreadService = les démonstrations du module "Concurrence & Threads".
 *
 *  1) simulerVentes()          : Thread + Runnable + synchronized + Lock
 *  2) valeurParCategorie()     : ExecutorService (un "service" = un pool de threads)
 */
public class ThreadService {

    /**
     * 1) Deux (ou plusieurs) vendeurs vendent LE MÊME produit EN MÊME TEMPS, chacun dans son thread.
     * Grâce à "synchronized" (dans Produit.retirerStock) et au Lock (dans Caisse),
     * le stock ne devient jamais négatif et la caisse est toujours juste.
     */
    public Caisse simulerVentes(Produit produit, String[] vendeurs, int nombreParVendeur) throws InterruptedException {
        Caisse caisse = new Caisse();
        List<Thread> threads = new ArrayList<>();
        List<VenteTask> taches = new ArrayList<>();

        int stockAvant = produit.getQuantiteStock();
        System.out.println("Stock de " + produit.getNom() + " avant : " + stockAvant);

        // On crée un thread par vendeur
        for (String nom : vendeurs) {
            VenteTask tache = new VenteTask(nom, produit, nombreParVendeur, caisse); // le travail (Runnable)
            Thread t = new Thread(tache, "thread-" + nom);                           // le thread qui fera le travail
            taches.add(tache);
            threads.add(t);
        }

        // start() lance le thread : son run() s'exécute EN PARALLÈLE du main
        for (Thread t : threads) {
            t.start();
        }

        // join() = le main ATTEND la fin de chaque thread avant de continuer
        for (Thread t : threads) {
            t.join();
        }

        // Ici, tous les threads sont terminés : on peut afficher les résultats en toute sécurité
        for (VenteTask tache : taches) {
            System.out.println("  " + tache.getNomVendeur() + " a vendu " + tache.getNombreVendus() + " pièce(s)");
        }
        System.out.println("Stock de " + produit.getNom() + " après : " + produit.getQuantiteStock());
        System.out.println("Caisse : " + caisse.getNombreVentes() + " ventes, " + caisse.getTotal() + " DH");
        return caisse;
    }

    /**
     * 2) Calcule la valeur du stock de chaque catégorie EN PARALLÈLE avec un pool de 3 threads.
     * Comme dans l'exercice des moyennes : chaque tâche traite UNE catégorie, de façon indépendante.
     */
    public Map<String, Double> valeurParCategorie(List<Produit> produits) throws InterruptedException {
        // Résultats partagés : on les protège avec synchronized (voir la méthode ajouterResultat)
        Map<String, Double> resultats = new HashMap<>();

        // Étape 1 : la liste des catégories (sans doublon)
        List<String> categories = new ArrayList<>();
        for (Produit p : produits) {
            String nom = p.getCategorie().nom();
            if (!categories.contains(nom)) {
                categories.add(nom);
            }
        }

        // Étape 2 : créer le service (pool de 3 threads)
        ExecutorService service = Executors.newFixedThreadPool(3);

        // Étape 3 : donner une tâche par catégorie (la tâche est écrite avec une LAMBDA : c'est un Runnable)
        for (String categorie : categories) {
            service.execute(() -> {
                double valeur = 0;
                for (Produit p : produits) {
                    if (p.getCategorie().nom().equals(categorie)) {
                        valeur = valeur + p.getPrix() * p.getQuantiteStock();
                    }
                }
                ajouterResultat(resultats, categorie, valeur);
                System.out.println("  " + Thread.currentThread().getName() + " a calculé " + categorie);
            });
        }

        // Étape 4 : arrêter le service (plus de nouvelles tâches, celles en cours continuent)
        service.shutdown();

        // Étape 5 : ATTENDRE la fin de toutes les tâches avant d'utiliser les résultats
        service.awaitTermination(1, TimeUnit.MINUTES);
        return resultats;
    }

    // "synchronized" : un seul thread à la fois peut écrire dans la Map partagée
    private synchronized void ajouterResultat(Map<String, Double> resultats, String categorie, double valeur) {
        resultats.put(categorie, valeur);
    }
}
