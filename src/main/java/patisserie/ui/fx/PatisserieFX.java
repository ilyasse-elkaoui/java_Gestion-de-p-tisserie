package patisserie.ui.fx;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import patisserie.exception.ProduitIntrouvableException;
import patisserie.exception.StockInsuffisantException;
import patisserie.model.*;
import patisserie.service.DonneesDemo;
import patisserie.service.PatisserieService;
import patisserie.service.StatistiqueService;

import java.time.LocalDate;

/**
 * PatisserieFX = la fenêtre graphique (JavaFX) pour gérer les produits.
 *
 * Vocabulaire JavaFX :
 *   - Stage   = la FENÊTRE
 *   - Scene   = le CONTENU de la fenêtre
 *   - Layouts = les "boîtes" qui rangent les éléments (BorderPane, VBox, HBox, GridPane)
 *   - TableView + ObservableList = un tableau qui se met à jour TOUT SEUL quand la liste change
 *   - Events  = ce qui se passe quand on clique (setOnAction)
 *
 * Pour lancer : mvn javafx:run   (ou la classe LanceurFX)
 */
public class PatisserieFX extends Application {

    private final PatisserieService service = DonneesDemo.creerService();
    private final StatistiqueService stats = new StatistiqueService();

    // ObservableList = une liste "observée" : le TableView se met à jour quand elle change
    private final ObservableList<Produit> donnees = FXCollections.observableArrayList(service.getProduits());

    private final TableView<Produit> tableau = new TableView<>();
    private final Label message = new Label("Bienvenue !");
    private final Label resume = new Label();

    // Champs du formulaire
    private final ComboBox<String> choixType = new ComboBox<>();
    private final TextField champNom = new TextField();
    private final TextField champPrix = new TextField();
    private final TextField champStock = new TextField();
    private final TextField champDetail = new TextField();

    /**
     * start() est appelée automatiquement par JavaFX au démarrage.
     * "stage" est la fenêtre principale, créée par JavaFX.
     */
    @Override
    public void start(Stage stage) {
        // ---------- 1) Le tableau des produits ----------
        // PropertyValueFactory<>("nom") appelle automatiquement la méthode getNom() du produit
        TableColumn<Produit, Integer> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Produit, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Produit, Double> colPrix = new TableColumn<>("Prix (DH)");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        TableColumn<Produit, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        TableColumn<Produit, String> colCategorie = new TableColumn<>("Catégorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("nomCategorie"));

        tableau.getColumns().add(colId);
        tableau.getColumns().add(colType);
        tableau.getColumns().add(colNom);
        tableau.getColumns().add(colPrix);
        tableau.getColumns().add(colStock);
        tableau.getColumns().add(colCategorie);
        tableau.setItems(donnees); // le tableau affiche l'ObservableList

        // ---------- 2) Le formulaire d'ajout (GridPane = une grille lignes/colonnes) ----------
        choixType.getItems().addAll("Gâteau", "Viennoiserie", "Chocolat");
        choixType.setValue("Gâteau");
        champNom.setPromptText("ex : Millefeuille");
        champPrix.setPromptText("ex : 25");
        champStock.setPromptText("ex : 10");
        champDetail.setPromptText("saveur / pâte / % cacao");

        GridPane formulaire = new GridPane();
        formulaire.setHgap(8);   // espace horizontal entre les cases
        formulaire.setVgap(8);   // espace vertical
        formulaire.add(new Label("Type"), 0, 0);   // (élément, colonne, ligne)
        formulaire.add(choixType, 1, 0);
        formulaire.add(new Label("Nom"), 0, 1);
        formulaire.add(champNom, 1, 1);
        formulaire.add(new Label("Prix"), 0, 2);
        formulaire.add(champPrix, 1, 2);
        formulaire.add(new Label("Stock"), 0, 3);
        formulaire.add(champStock, 1, 3);
        formulaire.add(new Label("Détail"), 0, 4);
        formulaire.add(champDetail, 1, 4);

        // ---------- 3) Les boutons et leurs ÉVÉNEMENTS ----------
        Button boutonAjouter = new Button("Ajouter");
        Button boutonSupprimer = new Button("Supprimer la sélection");
        Button boutonVendre = new Button("Vendre 1 pièce");

        // setOnAction(lambda) : le code de la lambda s'exécute quand on clique sur le bouton
        boutonAjouter.setOnAction(e -> ajouterProduit());
        boutonSupprimer.setOnAction(e -> supprimerProduit());
        boutonVendre.setOnAction(e -> vendreProduit());

        VBox panneauDroit = new VBox(10, new Label("Nouveau produit"), formulaire, boutonAjouter,
                new Label("Produit sélectionné"), new HBox(8, boutonVendre, boutonSupprimer));
        panneauDroit.setPadding(new Insets(10));

        // ---------- 4) La mise en page générale (BorderPane = haut / centre / droite / bas) ----------
        Label titre = new Label("Pâtisserie " + service.getPatisserie().getNom() + " - Gestion des produits");
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        BorderPane racine = new BorderPane();
        racine.setTop(titre);
        racine.setCenter(tableau);
        racine.setRight(panneauDroit);
        racine.setBottom(new VBox(4, resume, message));
        racine.setPadding(new Insets(10));

        mettreAJourResume();

        // ---------- 5) La scène dans la fenêtre ----------
        Scene scene = new Scene(racine, 980, 520);
        stage.setTitle("GestionPatisserie");
        stage.setScene(scene);
        stage.show(); // affiche la fenêtre
    }

    // Lit le formulaire, crée le bon type de produit et l'ajoute
    private void ajouterProduit() {
        try {
            int id = service.prochainIdProduit();
            String nom = champNom.getText().trim();
            if (nom.isEmpty()) {
                message.setText("Erreur : le nom est obligatoire.");
                return;
            }
            double prix = Double.parseDouble(champPrix.getText().replace(',', '.'));
            int stock = Integer.parseInt(champStock.getText().trim());
            String detail = champDetail.getText().trim();
            LocalDate expiration = LocalDate.now().plusDays(7);

            Produit p;
            String type = choixType.getValue();
            if (type.equals("Gâteau")) {
                p = new Gateau(id, nom, prix, stock, expiration, service.trouverCategorie("Gâteaux"), 8, detail);
            } else if (type.equals("Viennoiserie")) {
                p = new Viennoiserie(id, nom, prix, stock, expiration, service.trouverCategorie("Viennoiseries"), detail);
            } else {
                double cacao = detail.isEmpty() ? 50 : Double.parseDouble(detail);
                p = new Chocolat(id, nom, prix, stock, expiration, service.trouverCategorie("Chocolats"), cacao);
            }

            service.ajouterProduit(p); // dans la logique métier
            donnees.add(p);            // dans l'ObservableList -> le tableau se met à jour tout seul
            message.setText("Produit ajouté : " + p.getNom());
            champNom.clear();
            champPrix.clear();
            champStock.clear();
            champDetail.clear();
            mettreAJourResume();
        } catch (NumberFormatException e) {
            message.setText("Erreur : prix, stock et cacao doivent être des nombres.");
        } catch (IllegalArgumentException e) {
            message.setText("Erreur : " + e.getMessage());
        }
    }

    private void supprimerProduit() {
        Produit p = tableau.getSelectionModel().getSelectedItem(); // la ligne cliquée dans le tableau
        if (p == null) {
            message.setText("Sélectionnez d'abord un produit dans le tableau.");
            return;
        }
        try {
            service.supprimerProduit(p.getId());
            donnees.remove(p);
            message.setText("Produit supprimé : " + p.getNom());
            mettreAJourResume();
        } catch (ProduitIntrouvableException e) {
            message.setText("Erreur : " + e.getMessage());
        }
    }

    private void vendreProduit() {
        Produit p = tableau.getSelectionModel().getSelectedItem();
        if (p == null) {
            message.setText("Sélectionnez d'abord un produit dans le tableau.");
            return;
        }
        try {
            p.retirerStock(1);
            tableau.refresh(); // le stock a changé à l'intérieur de l'objet : on redessine le tableau
            message.setText("1 " + p.getNom() + " vendu. Stock restant : " + p.getQuantiteStock());
            mettreAJourResume();
        } catch (StockInsuffisantException e) {
            message.setText("Erreur : " + e.getMessage());
        }
    }

    // Résumé calculé avec les streams de StatistiqueService
    private void mettreAJourResume() {
        resume.setText(donnees.size() + " produits | valeur du stock : " + stats.valeurTotaleStock(donnees)
                + " DH | en rupture : " + stats.nombreProduitsEnRupture(donnees));
    }
}
