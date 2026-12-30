package patisserie.ui.fx;

import javafx.application.Application;

/**
 * LanceurFX = une petite classe qui démarre la fenêtre JavaFX.
 *
 * Pourquoi une classe à part ? Si on lance directement une classe qui hérite de Application
 * depuis l'éditeur, Java affiche parfois l'erreur "JavaFX runtime components are missing".
 * Passer par une classe "normale" avec un main() évite ce problème.
 */
public class LanceurFX {

    public static void main(String[] args) {
        Application.launch(PatisserieFX.class, args); // demande à JavaFX d'ouvrir la fenêtre
    }
}
