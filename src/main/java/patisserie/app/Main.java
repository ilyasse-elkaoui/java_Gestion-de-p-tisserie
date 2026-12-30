package patisserie.app;

import patisserie.service.DonneesDemo;
import patisserie.service.PatisserieService;
import patisserie.ui.MenuConsole;

/**
 * Main = le point de départ de l'application CONSOLE.
 *
 * public static void main(String[] args) :
 *   - public   : accessible de partout (Java doit pouvoir l'appeler)
 *   - static   : on l'appelle SANS créer d'objet Main
 *   - void     : la méthode ne renvoie rien
 *   - main     : le nom que Java cherche pour démarrer le programme
 *   - String[] args : les mots tapés après la commande java (ici on ne s'en sert pas)
 */
public class Main {

    public static void main(String[] args) {
        PatisserieService service = DonneesDemo.creerService(); // 1) on crée les données de départ
        MenuConsole menu = new MenuConsole(service);            // 2) on crée le menu
        menu.demarrer();                                        // 3) on lance le menu
    }
}
