package patisserie.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * CONCEPT : GÉNÉRICITÉ. <T> est un "type paramètre" : on le choisit quand on crée l'objet.
 *   Inventaire<Produit>    -> un inventaire de produits
 *   Inventaire<Ingredient> -> un inventaire d'ingrédients
 * Le MÊME code fonctionne pour n'importe quel type, sans copier-coller.
 */
public class Inventaire<T> {

    private final List<T> elements = new ArrayList<>(); // la liste des éléments de type T

    // Ajouter UN élément
    public void ajouter(T element) {
        elements.add(element);
    }

    /**
     * CONCEPT : PECS = "Producer Extends, Consumer Super".
     *
     * PRODUCER EXTENDS : la collection "source" nous DONNE des éléments (on la lit).
     * "? extends T" = une collection de T OU d'un sous-type de T.
     * Exemple : un Inventaire<Produit> peut recevoir une List<Gateau> (Gateau extends Produit).
     */
    public void ajouterTous(Collection<? extends T> source) {
        for (T element : source) {
            elements.add(element);
        }
    }

    /**
     * CONSUMER SUPER : la collection "destination" REÇOIT nos éléments (on écrit dedans).
     * "? super T" = une collection de T OU d'un type parent de T.
     * Exemple : un Inventaire<Produit> peut copier dans une List<Object>.
     */
    public void copierVers(Collection<? super T> destination) {
        for (T element : elements) {
            destination.add(element);
        }
    }

    // Recherche avec un Predicate (interface fonctionnelle : boolean test(T)) -> on donne une lambda
    public List<T> rechercher(Predicate<T> critere) {
        List<T> resultat = new ArrayList<>();
        for (T element : elements) {
            if (critere.test(element)) {
                resultat.add(element);
            }
        }
        return resultat;
    }

    /**
     * CONCEPT : MÉTHODE GÉNÉRIQUE. Le <E> est déclaré juste avant le type de retour.
     * "List<? extends E>" permet d'afficher une List<Gateau>, une List<Client>...
     */
    public static <E> void afficher(String titre, List<? extends E> liste) {
        System.out.println(titre);
        for (E element : liste) {
            System.out.println("  - " + element);
        }
    }

    public int taille() {
        return elements.size();
    }

    public List<T> getElements() {
        return elements;
    }
}
