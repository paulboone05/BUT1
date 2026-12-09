package fr.ulille.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;

import fr.ulille.controller.MapController;
import fr.ulille.modele.Arete;
import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

import java.util.ArrayList;
import java.util.List;

/**
 * Panel qui affiche la liste des trajets trouvés après une recherche.
 * Chaque carte de trajet permet un clic (sélection sur la carte) et
 * un double clic (ouverture du détail).
 *
 * @author Mathias Thiebaut
 * @version 1.0
 */
public class ResultatsPanelView extends PanelView {

    private static final double PANEL_WIDTH = 320;

    private final MainView mainView;
    private final List<Voyage> voyages;
    private final String departVille;
    private final String arriveeVille;
    private List<TrajetData> allTrajets;
    private TextField departureField;
    private TextField arrivalField;

    // Référence partagée avec MainView : la sélection survit au changement de
    // panneau.
    private final List<Voyage> selectedVoyages;

    // Conservé pour pouvoir retirer une carte sans tout reconstruire.
    private VBox trajetsContainer;

    private final String[] VILLES = {
            "Paris", "Lille", "Rouen", "Reims", "Dijon", "Lyon", "Nantes",
            "Rennes", "Bordeaux", "Strasbourg", "Clermont-Ferrand", "Le Havre",
            "Brest", "Toulouse", "Montpellier", "Nice", "Marseille",
            "Grenoble", "Nancy", "Saint-Étienne"
    };

    private Image imgSwap, imgBack, imgHistory, imgPin, imgTrain,
            imgPlane, imgBus, imgCo2, imgClock, imgBookmark, imgBookmarkFilled,
            imgLeaf, imgEuro, imgSeparator;

    /**
     * Construit le panneau de résultats.
     *
     * @param mainView     la vue mère
     * @param voyages      les résultats de la recherche
     * @param departVille  ville de départ affichée dans l'en-tête
     * @param arriveeVille ville d'arrivée affichée dans l'en-tête
     */
    public ResultatsPanelView(MainView mainView, List<Voyage> voyages, String departVille, String arriveeVille) {
        super(10);
        this.mainView = mainView;
        this.voyages = voyages;
        this.selectedVoyages = mainView.getSelectedVoyages();
        this.departVille = (departVille != null) ? departVille : "Paris";
        this.arriveeVille = (arriveeVille != null) ? arriveeVille : "Lyon";
        initIcons();
        initComponent();
    }

    @Override
    public Parent getRoot() {
        return this;
    }

    /**
     * Renvoie les données de trajet actuellement affichées.
     *
     * @return la liste des données de trajet actuellement construites
     */
    public List<TrajetData> getAllTrajets() {
        return allTrajets;
    }

    private Image loadIcon(String name) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + name));
    }

    private void initIcons() {
        imgSwap = loadIcon("swap.png");
        imgBack = loadIcon("arrow_left.png");
        imgHistory = loadIcon("history.png");
        imgPin = loadIcon("red_pointer.png");
        imgTrain = loadIcon("train.png");
        imgPlane = loadIcon("avion.png");
        imgBus = loadIcon("autobus.png");
        imgCo2 = loadIcon("co2.png");
        imgClock = loadIcon("clock.png");
        imgBookmark = loadIcon("favori.png");
        imgBookmarkFilled = loadIcon("favori_filled.png");
        imgLeaf = loadIcon("leaf.png");
        imgEuro = loadIcon("euro.png");
        imgSeparator = loadIcon("small_horizontal_separator.png");
    }

    private void initComponent() {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        this.setPadding(new Insets(30));
        this.setPrefSize(434, 879);
        this.setMaxSize(434, 879);

        this.getChildren().add(buildHeader());

        HBox navBar = new HBox();
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(0, 12, 0, 0));

        ImageView backBtn = iconView(imgBack, 20);
        backBtn.setPickOnBounds(true);
        backBtn.setStyle("-fx-cursor: hand;");
        backBtn.setOnMouseClicked(e -> mainView.showPreferences());

        Region spacerNav = new Region();
        HBox.setHgrow(spacerNav, Priority.ALWAYS);

        ImageView historyBtn = iconView(imgHistory, 20);
        historyBtn.setPickOnBounds(true);
        historyBtn.setStyle("-fx-cursor: hand;");
        historyBtn.setOnMouseClicked(e -> mainView.showHistorique());

        navBar.getChildren().addAll(backBtn, spacerNav, historyBtn);
        this.getChildren().add(navBar);

        VBox trajets = new VBox(10);
        trajets.setPadding(new Insets(2, 4, 2, 2));
        this.trajetsContainer = trajets;
        allTrajets = new ArrayList<>();

        rebuildTrajets();

        ScrollPane scrollPane = new ScrollPane(trajets);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: white; -fx-background-color: white; -fx-border-color: transparent; -fx-padding: 0;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.getChildren().add(scrollPane);

        javafx.application.Platform.runLater(() -> {
            ScrollBar vbar = (ScrollBar) scrollPane.lookup(".scroll-bar:vertical");
            if (vbar != null) {
                vbar.visibleProperty().addListener((obs, old, visible) -> {
                    trajets.setPadding(visible
                            ? new Insets(2, 4, 2, 2)
                            : new Insets(2, 12, 2, 2));
                });
                trajets.setPadding(vbar.isVisible()
                        ? new Insets(2, 4, 2, 2)
                        : new Insets(2, 12, 2, 2));
            }
        });
    }

    /**
     * Reconstruit la liste de cartes en combinant les trajets sélectionnés (placés
     * en haut, pour préserver une comparaison entre recherches) et les résultats
     * courants, puis applique le filtre par mode.
     */
    private void rebuildTrajets() {
        if (trajetsContainer == null)
            return;
        trajetsContainer.getChildren().clear();
        allTrajets.clear();

        List<ModaliteTransport> modesActifs = mainView.getModesActifs();

        // Trajets déjà sélectionnés mais absents de la nouvelle recherche : en tête de
        // liste.
        List<Voyage> candidats = new ArrayList<>();
        for (Voyage v : selectedVoyages) {
            if (!v.getAretes().isEmpty() && !voyages.contains(v)) {
                candidats.add(v);
            }
        }
        candidats.addAll(voyages);

        List<Voyage> aAfficher = new ArrayList<>();
        for (Voyage v : candidats) {
            if (v.getAretes().isEmpty())
                continue;
            if (MainView.utiliseUniquementModesActifs(v, modesActifs)) {
                aAfficher.add(v);
            }
        }

        // Trajet le moins polluant : il recevra le marqueur "éco".
        // On note aussi le plus polluant : il sert de référence au calcul du
        // CO2 évité dans les statistiques si l'utilisateur valide un trajet.
        double minCo2Val = Double.MAX_VALUE;
        double maxCo2Val = 0;
        for (Voyage v : aAfficher) {
            double co2 = v.coutTotal(TypeCout.CO2);
            if (co2 < minCo2Val) {
                minCo2Val = co2;
            }
            if (co2 > maxCo2Val) {
                maxCo2Val = co2;
            }
        }
        for (Voyage v : aAfficher) {
            v.setCo2PireRecherche(maxCo2Val);
        }

        for (Voyage voyage : aAfficher) {
            TrajetData td = buildTrajetData(voyage, minCo2Val);
            allTrajets.add(td);
        }

        TrajetData reference = allTrajets.isEmpty() ? null : allTrajets.get(0);
        for (TrajetData td : allTrajets) {
            StackPane card = wrapInCard(buildTrajetCard(td, reference), selectedVoyages.contains(td.voyage));
            addDetailClick(card, td, td.voyage);
            trajetsContainer.getChildren().add(card);
        }

        if (allTrajets.isEmpty()) {
            Label empty = new Label("Aucun trajet trouvé");
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #999;");
            empty.setPadding(new Insets(40, 0, 0, 0));
            HBox centered = new HBox(empty);
            centered.setAlignment(Pos.CENTER);
            trajetsContainer.getChildren().add(centered);
        }
    }

    @Override
    public void refreshFilter() {
        rebuildTrajets();
    }

    /**
     * Reconstruit les cartes pour réafficher l'état favori à jour. Appelée au
     * retour sur le panneau, après une éventuelle modification depuis
     * l'historique.
     */
    public void rafraichirFavoris() {
        rebuildTrajets();
    }

    /**
     * Encapsule un contenu dans un cadre arrondi avec ombre portée.
     */
    private StackPane wrapInCard(javafx.scene.Node content, boolean selected) {
        StackPane card = new StackPane(content);
        card.setPadding(new Insets(8));
        DropShadow shadow = new DropShadow();
        shadow.setRadius(4);
        shadow.setOffsetY(2);
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        card.setEffect(shadow);
        setCardSelected(card, selected);
        return card;
    }

    /**
     * Applique le style de bordure d'une carte selon son état de sélection.
     */
    private void setCardSelected(StackPane card, boolean selected) {
        String borderColor = selected ? "#2e7d32" : "#e0e0e0";
        String borderWidth = selected ? "2" : "1";
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + borderColor + ";" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: " + borderWidth + ";" +
                        "-fx-cursor: hand;");
    }

    /**
     * Relance une recherche en ne reprenant que les villes du formulaire
     * d'en-tête. Ne fait rien si la saisie est vide ou identique.
     */
    private void relancerRecherche() {
        String dep = departureField.getText().trim();
        String arr = arrivalField.getText().trim();
        if (dep.isEmpty() || arr.isEmpty() || dep.equalsIgnoreCase(arr))
            return;
        mainView.rechercher(dep, arr);
    }

    private VBox buildHeader() {
        VBox citiesSection = new VBox(10);
        citiesSection.setPadding(new Insets(0, 0, 5, 0));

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

        HBox departureCombo = createSearchableComboBox(departVille, true);
        HBox arrivalCombo = createSearchableComboBox(arriveeVille, false);
        combos.getChildren().addAll(departureCombo, arrivalCombo);

        Button swapBtn = new Button("⇅");
        swapBtn.setStyle(
                "-fx-font-size: 24; -fx-background-color: transparent; -fx-text-fill: #555555; -fx-cursor: hand;");
        swapBtn.setOnAction(e -> {
            String temp = departureField.getText();
            departureField.setText(arrivalField.getText());
            arrivalField.setText(temp);
            relancerRecherche();
        });

        citySelectionLayout.getChildren().addAll(routeIndicator, combos, swapBtn);
        citiesSection.getChildren().add(citySelectionLayout);
        return citiesSection;
    }

    private SVGPath createPin(Color color) {
        SVGPath pin = new SVGPath();
        pin.setContent(
                "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z");
        pin.setFill(color);
        pin.setScaleX(0.85);
        pin.setScaleY(0.85);
        return pin;
    }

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

    // --- Conversion Voyage -> TrajetData ---

    private TrajetData buildTrajetData(Voyage voyage, double minCo2Val) {
        List<Arete> aretes = voyage.getAretes();

        String[] villesArr = new String[aretes.size() + 1];
        villesArr[0] = ((Ville) aretes.get(0).getDepart()).getName();
        for (int i = 0; i < aretes.size(); i++) {
            villesArr[i + 1] = ((Ville) aretes.get(i).getArrivee()).getName();
        }

        Image[] modesArr = new Image[aretes.size()];
        for (int i = 0; i < aretes.size(); i++) {
            modesArr[i] = getIconeMode(aretes.get(i).getModalite());
        }

        Image mainModeImg = getIconeMode(aretes.get(0).getModalite());
        boolean eco = voyage.coutTotal(TypeCout.CO2) <= minCo2Val + 0.01;
        String prix = String.valueOf((int) voyage.coutTotal(TypeCout.PRIX));
        String co2 = String.format("%.2f kg", voyage.coutTotal(TypeCout.CO2));
        String duree = (int) voyage.coutTotal(TypeCout.TEMPS) + " min";

        return new TrajetData(mainModeImg, prix, null, co2, duree, villesArr, modesArr, eco, voyage);
    }

    /** @return l'icône correspondant à la modalité (train par défaut) */
    private Image getIconeMode(ModaliteTransport mode) {
        if (mode == ModaliteTransport.TRAIN)
            return imgTrain;
        if (mode == ModaliteTransport.AVION)
            return imgPlane;
        if (mode == ModaliteTransport.BUS)
            return imgBus;
        return imgTrain;
    }

    /** @return la couleur associée à la modalité */
    private Color getColorForMode(ModaliteTransport mode) {
        if (mode == ModaliteTransport.TRAIN)
            return Color.web("#8BC34A");
        if (mode == ModaliteTransport.AVION)
            return Color.ORANGE;
        if (mode == ModaliteTransport.BUS)
            return Color.web("#42A5F5");
        return Color.GRAY;
    }

    private ImageView sep() {
        return iconView(imgSeparator, 10);
    }

    /**
     * Construit la carte d'un trajet : ligne d'infos, itinéraire et signet favori.
     * Le marqueur éco remplace l'alignement standard pour le trajet le moins
     * polluant.
     */
    private VBox buildTrajetCard(TrajetData data, TrajetData reference) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(370);

        HBox infos = buildInfosRow(data, reference);
        VBox itinBlock = buildItineraire(data.villes, data.modes);

        if (data.eco) {
            StackPane bottomRow = new StackPane();
            ImageView bm = buildToggleBookmark(18, data);
            bottomRow.getChildren().addAll(iconView(imgLeaf, 18), bm);
            StackPane.setAlignment(bottomRow.getChildren().get(0), Pos.CENTER);
            StackPane.setAlignment(bm, Pos.CENTER_RIGHT);
            box.getChildren().addAll(infos, itinBlock, bottomRow);
        } else {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox bookmarkRow = new HBox(spacer, buildToggleBookmark(18, data));
            box.getChildren().addAll(infos, itinBlock, bookmarkRow);
        }
        return box;
    }

    private HBox buildInfosRow(TrajetData data, TrajetData reference) {
        HBox infos = new HBox(3);
        infos.setAlignment(Pos.CENTER);
        infos.setMaxWidth(360);

        boolean isReference = (data == reference);

        infos.getChildren().add(iconView(data.mainMode, 20));

        // Prix
        infos.getChildren().add(iconView(imgEuro, 12));
        infos.getChildren().add(makeLabel(data.prix));
        infos.getChildren().add(buildTriangleLabel(
                data.voyage.coutTotal(TypeCout.PRIX),
                reference != null ? reference.voyage.coutTotal(TypeCout.PRIX) : 0,
                isReference));

        infos.getChildren().add(sep());

        // CO2
        infos.getChildren().add(iconView(imgCo2, 16));
        infos.getChildren().add(makeLabel(data.co2));
        infos.getChildren().add(buildTriangleLabel(
                data.voyage.coutTotal(TypeCout.CO2),
                reference != null ? reference.voyage.coutTotal(TypeCout.CO2) : 0,
                isReference));

        infos.getChildren().add(sep());

        // Durée
        infos.getChildren().add(iconView(imgClock, 14));
        infos.getChildren().add(makeLabel(data.duree));
        infos.getChildren().add(buildTriangleLabel(
                data.voyage.coutTotal(TypeCout.TEMPS),
                reference != null ? reference.voyage.coutTotal(TypeCout.TEMPS) : 0,
                isReference));

        return infos;
    }

    /**
     * Construit le triangle indicateur d'une valeur par rapport à la référence
     * (premier voyage de la liste) : vert si meilleur, rouge si pire, gris sinon.
     */
    private Label buildTriangleLabel(double value, double referenceValue, boolean isReference) {
        String text;
        String color;
        if (isReference) {
            text = "–";
            color = "#999999";
        } else if (value < referenceValue - 0.01) {
            text = "▲";
            color = "#2E9E3F";
        } else if (value > referenceValue + 0.01) {
            text = "▼";
            color = "#E53935";
        } else {
            text = "–";
            color = "#999999";
        }
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        return label;
    }

    private Label makeLabel(String text) {
        return new Label(text);
    }

    private VBox buildItineraire(String[] villes, Image[] modes) {
        HBox row1 = new HBox();
        row1.setAlignment(Pos.CENTER);

        HBox row2 = new HBox();
        row2.setAlignment(Pos.CENTER);

        double totalWidth = 350;
        double chevronWidth = 25;
        double chevronsTotalWidth = (villes.length - 1) * chevronWidth;
        double labelMaxWidth = (totalWidth - chevronsTotalWidth) / villes.length;

        for (int i = 0; i < villes.length; i++) {
            Label v = new Label(villes[i]);
            v.setAlignment(Pos.CENTER);
            v.setMinWidth(0);
            v.setPrefWidth(labelMaxWidth);
            v.setMaxWidth(labelMaxWidth);
            row1.getChildren().add(v);

            Region emptyUnderCity = new Region();
            emptyUnderCity.setMinWidth(0);
            emptyUnderCity.setPrefWidth(labelMaxWidth);
            emptyUnderCity.setMaxWidth(labelMaxWidth);
            row2.getChildren().add(emptyUnderCity);

            if (i < villes.length - 1) {
                Label chev = new Label(">");
                chev.setMinWidth(chevronWidth);
                chev.setMaxWidth(chevronWidth);
                chev.setAlignment(Pos.CENTER);
                row1.getChildren().add(chev);

                HBox iconBox = new HBox(iconView(modes[i], 18));
                iconBox.setMinWidth(chevronWidth);
                iconBox.setMaxWidth(chevronWidth);
                iconBox.setAlignment(Pos.CENTER);
                row2.getChildren().add(iconBox);
            }
        }

        VBox block = new VBox(2, row1, row2);
        block.setAlignment(Pos.CENTER);
        block.setMaxWidth(totalWidth);
        return block;
    }

    /**
     * Construit le signet favori cliquable d'une carte. Le clic est consommé
     * pour éviter de remonter au StackPane parent et déclencher la sélection.
     *
     * @param size taille de l'icône
     * @param data les infos du trajet
     * @return l'ImageView prête à insérer
     */
    private ImageView buildToggleBookmark(double size, TrajetData data) {
        boolean dejaFavori = mainView.estFavori(data.voyage);
        data.favori = dejaFavori;

        ImageView iv = new ImageView(dejaFavori ? imgBookmarkFilled : imgBookmark);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        iv.setPickOnBounds(true);
        iv.setStyle("-fx-cursor: hand;");
        iv.setOnMouseClicked(e -> {
            if (iv.getImage() == imgBookmark) {
                iv.setImage(imgBookmarkFilled);
                data.favori = true;
                mainView.ajouterFavori(data);
            } else {
                iv.setImage(imgBookmark);
                data.favori = false;
                mainView.retirerFavori(data);
            }
            e.consume();
        });
        return iv;
    }

    /**
     * Branche les clics d'une carte : simple clic pour la sélection,
     * double clic pour l'ouverture du détail.
     */
    private void addDetailClick(StackPane card, TrajetData td, Voyage voyage) {
        card.setOnMouseClicked(e -> {
            if (e.getClickCount() >= 2) {
                ouvrirDetails(td, voyage);
            } else {
                toggleSelection(card, voyage);
            }
        });
    }

    /**
     * Bascule la sélection d'un trajet, en mettant à jour la bordure et le
     * tracé sur la carte. Si le voyage venait d'une recherche précédente
     * (pas dans la liste courante), le décocher retire aussi la carte.
     */
    private void toggleSelection(StackPane card, Voyage voyage) {
        MapController mc = mainView.getMapController();
        if (selectedVoyages.remove(voyage)) {
            setCardSelected(card, false);
            if (mc != null)
                mc.retirerTrajet(voyage);
            if (!voyages.contains(voyage) && trajetsContainer != null) {
                trajetsContainer.getChildren().remove(card);
            }
        } else {
            selectedVoyages.add(voyage);
            setCardSelected(card, true);
            if (mc != null)
                mc.ajouterTrajet(voyage);
        }
    }

    /** Ouvre la vue détail pour un voyage donné. */
    private void ouvrirDetails(TrajetData td, Voyage voyage) {
        mainView.afficherVoyage(voyage);
        DetailPanelView detail = new DetailPanelView(mainView, voyage, td);
        mainView.switchPanel(detail);
    }

    /**
     * Redessine sur la carte tous les trajets sélectionnés. Appelée au retour
     * de la vue détail pour rétablir la comparaison.
     */
    public void restoreMapSelection() {
        MapController mc = mainView.getMapController();
        if (mc == null)
            return;
        mc.clearTrajet();
        for (Voyage v : selectedVoyages) {
            mc.ajouterTrajet(v);
        }
    }

    /**
     * Remplit le menu d'autocomplétion en fonction du préfixe saisi et
     * désactive la ville déjà choisie dans l'autre champ.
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
                    relancerRecherche();
                });
                menu.getItems().add(item);
            }
        }
    }

    private ImageView iconView(Image img, double size) {
        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        return iv;
    }
}
