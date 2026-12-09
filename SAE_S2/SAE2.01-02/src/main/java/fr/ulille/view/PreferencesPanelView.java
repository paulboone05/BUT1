package fr.ulille.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import fr.ulille.modele.TypeCout;
import fr.ulille.view.components.ContrastRangeFilter;

/**
 * Panneau d'accueil de l'application. Permet de saisir les villes, régler les
 * bornes des 3 critères et ordonner ceux-ci par glisser deposé pour
 * définir leur poids (1er = 0.5, 2e = 0.3, 3e = 0.2).
 *
 * @author Paul Boone
 * @version 1.0
 */
public class PreferencesPanelView extends PanelView {

    private VBox filtersBox;

    private TextField departureField;
    private TextField arrivalField;
    private MainView mainView;

    private final String[] VILLES = {
            "Paris", "Lille", "Rouen", "Reims", "Dijon", "Lyon", "Nantes",
            "Rennes", "Bordeaux", "Strasbourg", "Clermont-Ferrand", "Le Havre",
            "Brest", "Toulouse", "Montpellier", "Nice", "Marseille",
            "Grenoble", "Nancy", "Saint-Étienne"
    };

    /**
     * Construit le panneau de préférences.
     *
     * @param mainView la vue mère à qui transmettre la recherche
     */
    public PreferencesPanelView(MainView mainView) {
        super(15);
        this.mainView = mainView;
        initComponent();
    }

    @Override
    public Parent getRoot() {
        return this;
    }

    /**
     * Construit le panneau complet : section villes, titre, encart des 3
     * sliders et bouton Rechercher.
     */
    private void initComponent() {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        this.setPadding(new Insets(30));
        this.setPrefSize(434, 879);
        this.setMaxSize(434, 879);

        // --- 1. SECTION VILLES ---
        VBox citiesSection = new VBox(10);
        citiesSection.setPadding(new Insets(10, 0, 15, 0));

        HBox citySelectionLayout = new HBox(15);
        citySelectionLayout.setAlignment(Pos.CENTER_LEFT);

        VBox routeIndicator = new VBox(0);
        routeIndicator.setAlignment(Pos.CENTER);

        SVGPath startPin = createPin(Color.web("#7F8C8D"));
        Line verticalLine = new Line(0, 0, 0, 38);
        verticalLine.setStroke(Color.web("#7F8C8D"));
        verticalLine.getStrokeDashArray().addAll(2d, 3d);
        SVGPath endPin = createPin(Color.web("#EB5757"));
        routeIndicator.getChildren().addAll(startPin, verticalLine, endPin);

        VBox combos = new VBox(16);
        combos.setAlignment(Pos.CENTER_LEFT);

        HBox departureCombo = createSearchableComboBox("Paris", true);
        HBox arrivalCombo = createSearchableComboBox("Lyon", false);
        combos.getChildren().addAll(departureCombo, arrivalCombo);

        Button swapBtn = new Button("⇅");
        swapBtn.setStyle(
                "-fx-font-size: 24; -fx-background-color: transparent; -fx-text-fill: #555555; -fx-cursor: hand;");
        swapBtn.setOnAction(e -> {
            String temp = departureField.getText();
            departureField.setText(arrivalField.getText());
            arrivalField.setText(temp);
        });

        citySelectionLayout.getChildren().addAll(routeIndicator, combos, swapBtn);
        citiesSection.getChildren().add(citySelectionLayout);

        // --- 2. SECTION PRÉFÉRENCES ---
        Label prefTitle = new Label("Préférences :");
        prefTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // --- 3. SECTION FILTRES ---
        filtersBox = new VBox(20);
        filtersBox.setStyle(
                "-fx-border-color: #D6C7FF; -fx-border-style: dashed; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-padding: 20;");

        ContrastRangeFilter contrastRangeFilterTemps = new ContrastRangeFilter("Temps (en minutes)", "Temps maximal : ",
                0, 1000, 0, 240, " min", filtersBox, TypeCout.TEMPS);
        ContrastRangeFilter contrastRangeFilterPrix = new ContrastRangeFilter("Prix (en €)", "Prix maximal : ", 0, 1000,
                0, 150, " €", filtersBox, TypeCout.PRIX);
        ContrastRangeFilter contrastRangeFilterCo2 = new ContrastRangeFilter("Pollution (en Kg de CO2)",
                "Consommation maximale : ", 0, 500, 0, 100, " kg", filtersBox, TypeCout.CO2);

        filtersBox.getChildren().addAll(
                contrastRangeFilterTemps,
                contrastRangeFilterCo2,
                contrastRangeFilterPrix);

        // --- 4. BOUTON RECHERCHER ---

        Button searchBtn = new Button("Rechercher");
        searchBtn.setStyle(
                "-fx-background-color: white; -fx-border-color: #666666; -fx-border-radius: 6; -fx-padding: 10 25; -fx-font-size: 14; -fx-cursor: hand;");
        searchBtn.setOnAction(e -> {
            double[] poids = getPoidsSelonOrdre();

            mainView.rechercher(
                    departureField.getText(),
                    arrivalField.getText(),
                    poids[0], // temps
                    poids[1], // co2
                    poids[2], // prix
                    contrastRangeFilterTemps.getCurrentMinValue(),
                    contrastRangeFilterTemps.getCurrentMaxValue(),
                    contrastRangeFilterCo2.getCurrentMinValue(),
                    contrastRangeFilterCo2.getCurrentMaxValue(),
                    contrastRangeFilterPrix.getCurrentMinValue(),
                    contrastRangeFilterPrix.getCurrentMaxValue());
        });

        HBox footer = new HBox(searchBtn);
        footer.setAlignment(Pos.BOTTOM_RIGHT);
        VBox.setVgrow(footer, Priority.ALWAYS);

        this.getChildren().addAll(citiesSection, prefTitle, filtersBox, footer);
    }

    /**
     * Remplit le menu d'autocomplétion d'après le préfixe saisi. Désactive la ville
     * déjà choisie dans l'autre champ.
     */
    private void remplirMenu(ContextMenu menu, TextField field, boolean estDepart) {
        menu.getItems().clear();
        String typed = field.getText().trim().toLowerCase();

        String autreVille = "";
        if (estDepart && arrivalField != null) {
            autreVille = arrivalField.getText().trim();
        } else if (!estDepart && departureField != null) {
            autreVille = departureField.getText().trim();
        }

        for (String ville : VILLES) {
            if (typed.isEmpty() || ville.toLowerCase().contains(typed)) {
                MenuItem item = new MenuItem(ville);
                if (ville.equalsIgnoreCase(autreVille)) {
                    item.setDisable(true);
                    item.setStyle("-fx-opacity: 0.4;");
                }
                item.setOnAction(e -> {
                    field.setText(ville);
                    field.positionCaret(ville.length());
                    menu.hide();
                });
                menu.getItems().add(item);
            }
        }
    }

    /**
     * Construit un marqueur en forme de goutte (SVG) de la couleur donnée.
     */
    private SVGPath createPin(Color color) {
        SVGPath pin = new SVGPath();
        pin.setContent(
                "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z");
        pin.setFill(color);
        pin.setScaleX(0.85);
        pin.setScaleY(0.85);
        return pin;
    }

    /**
     * Construit une combobox avec possibilité de recherche
     *
     * @param initialValue valeur pré-remplie
     * @param isDeparture  true pour le champ départ, false pour l'arrivée
     * @return la HBox prête à insérer
     */
    private HBox createSearchableComboBox(String initialValue, boolean isDeparture) {
        HBox customCombo = new HBox(0);
        customCombo.setAlignment(Pos.CENTER_LEFT);
        customCombo.setPrefWidth(280);
        customCombo.setStyle(
                "-fx-background-color: #f4f5f7; -fx-background-radius: 10; -fx-border-color: #E0E0E0; -fx-border-radius: 10;");

        TextField textField = new TextField(initialValue);
        textField.setPrefWidth(250);
        textField.setStyle("-fx-background-color: transparent; -fx-font-size: 14; -fx-padding: 6 10;");
        HBox.setHgrow(textField, Priority.ALWAYS);

        if (isDeparture) {
            this.departureField = textField;
        } else {
            this.arrivalField = textField;
        }

        Button arrowBtn = new Button("▼");
        arrowBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #888888; -fx-font-size: 10; -fx-padding: 0 10 0 0; -fx-cursor: hand;");

        ContextMenu suggestionsMenu = new ContextMenu();

        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!textField.isFocused())
                return;
            remplirMenu(suggestionsMenu, textField, isDeparture);
            if (!suggestionsMenu.getItems().isEmpty()) {
                if (!suggestionsMenu.isShowing()) {
                    suggestionsMenu.show(textField, Side.BOTTOM, 0.0, 0.0);
                }
            } else {
                suggestionsMenu.hide();
            }
        });

        arrowBtn.setOnAction(e -> {
            textField.requestFocus();
            remplirMenu(suggestionsMenu, textField, isDeparture);
            suggestionsMenu.show(customCombo, Side.BOTTOM, 0.0, 0.0);
        });

        textField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal)
                suggestionsMenu.hide();
        });

        customCombo.getChildren().addAll(textField, arrowBtn);
        return customCombo;
    }

    /**
     * Calcule les poids des trois critères selon l'ordre actuel des sliders dans la
     * VBox : 0.5 pour le premier, 0.3 pour le deuxième, 0.2 pour le dernier.
     *
     * @return tableau {poidsTemps, poidsCo2, poidsPrix}
     */
    private double[] getPoidsSelonOrdre() {
        double poidsTemps = 0;
        double poidsCo2 = 0;
        double poidsPrix = 0;

        double[] valeurs = { 0.5, 0.3, 0.2 };

        for (int i = 0; i < filtersBox.getChildren().size(); i++) {

            ContrastRangeFilter filter = (ContrastRangeFilter) filtersBox.getChildren().get(i);

            switch (filter.getTypeCout()) {
                case TEMPS -> poidsTemps = valeurs[i];
                case CO2 -> poidsCo2 = valeurs[i];
                case PRIX -> poidsPrix = valeurs[i];
            }
        }

        return new double[] { poidsTemps, poidsCo2, poidsPrix };
    }

}