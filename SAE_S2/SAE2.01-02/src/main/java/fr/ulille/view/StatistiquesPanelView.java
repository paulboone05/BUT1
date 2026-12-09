package fr.ulille.view;

import java.util.List;

import fr.ulille.modele.TypeCout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Panneau de statistiques de l'utilisateur, calculées à partir de son
 * historique : totaux (prix, CO2, temps, nombre de trajets), évolution des
 * coûts trajet par trajet et pourcentage de CO2 évité.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class StatistiquesPanelView extends PanelView {

    private final MainView mainView;
    private final List<TrajetData> historique;

    private Image imgBack, imgEuro, imgCo2, imgClock, imgPlane;

    private AreaChart<Number, Number> chart;
    private XYChart.Series<Number, Number> seriePrix;
    private XYChart.Series<Number, Number> serieCo2;
    private XYChart.Series<Number, Number> serieTemps;

    private static final String COULEUR_PRIX = "#B8860B";
    private static final String COULEUR_CO2 = "#1B5E20";
    private static final String COULEUR_TEMPS = "#1A4D8F";

    /**
     * @param mainView   la vue mère
     * @param historique la liste des trajets validés
     */
    public StatistiquesPanelView(MainView mainView, List<TrajetData> historique) {
        super(15);
        this.mainView = mainView;
        this.historique = historique;
        initIcons();
        initComponent();
    }

    @Override
    public Parent getRoot() {
        return this;
    }

    private Image loadIcon(String name) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + name));
    }

    private void initIcons() {
        imgBack = loadIcon("arrow_left.png");
        imgEuro = loadIcon("euro.png");
        imgCo2 = loadIcon("co2.png");
        imgClock = loadIcon("clock.png");
        imgPlane = loadIcon("avion.png");
    }

    /**
     * Construit le panneau : en-tête, quatre cartes de totaux, graphe
     * d'évolution avec cases à cocher et donut de CO2 évité.
     */
    private void initComponent() {
        this.setStyle(
                "-fx-background-color: #ECECEC; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        this.setPadding(new Insets(25));
        this.setPrefSize(1100, 760);
        this.setMaxSize(1100, 760);

        // --- Totaux calculés depuis l'historique ---
        double totalPrix = 0;
        double totalCo2 = 0;
        double totalTemps = 0;
        double totalCo2Pire = 0;
        int nbTrajets = historique.size();

        for (TrajetData td : historique) {
            totalPrix += td.voyage.coutTotal(TypeCout.PRIX);
            totalCo2 += td.voyage.coutTotal(TypeCout.CO2);
            totalTemps += td.voyage.coutTotal(TypeCout.TEMPS);
            double pire = td.voyage.getCo2PireRecherche();
            // Si la valeur n'a pas été enregistrée (ancienne sauvegarde), on
            // prend le CO2 du trajet lui-même : contribution neutre au calcul.
            totalCo2Pire += (pire > 0) ? pire : td.voyage.coutTotal(TypeCout.CO2);
        }

        // --- En-tête ---
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        header.setPadding(new Insets(12, 16, 12, 16));

        ImageView backIcon = iconView(imgBack, 20);
        backIcon.setPickOnBounds(true);
        backIcon.setStyle("-fx-cursor: hand;");
        backIcon.setOnMouseClicked(e -> mainView.showHistorique());

        Region spacerL = new Region();
        Region spacerR = new Region();
        HBox.setHgrow(spacerL, Priority.ALWAYS);
        HBox.setHgrow(spacerR, Priority.ALWAYS);

        Label title = new Label("Statistiques des voyages");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        header.getChildren().addAll(backIcon, spacerL, title, spacerR);

        // --- Cartes de totaux ---
        HBox cardsRow = new HBox(15);
        cardsRow.setAlignment(Pos.CENTER);
        cardsRow.getChildren().addAll(
                buildStatCard(imgEuro, "Total dépensé", (int) totalPrix + " €", "#D9C2E0"),
                buildStatCard(imgCo2, "Total d'émissions", String.format("%.0f kg", totalCo2), "#C2E0C8"),
                buildStatCard(imgClock, "Temps total de trajet", (int) totalTemps + " min", "#C2CCE0"),
                buildStatCard(imgPlane, "Nombre total de trajets", String.valueOf(nbTrajets), "#E0C8C2"));
        for (javafx.scene.Node n : cardsRow.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        // --- Ligne du bas : graphe + donut ---
        HBox bottomRow = new HBox(15);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);

        VBox chartBox = buildChartBox();
        HBox.setHgrow(chartBox, Priority.ALWAYS);

        VBox donutBox = buildDonutBox(totalCo2, totalCo2Pire);

        bottomRow.getChildren().addAll(chartBox, donutBox);

        this.getChildren().addAll(header, cardsRow, bottomRow);
    }

    /**
     * Construit une carte de total (icône colorée + libellé + valeur).
     */
    private VBox buildStatCard(Image icone, String libelle, String valeur, String couleurPastille) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        StackPane pastille = new StackPane();
        javafx.scene.shape.Circle cercle = new javafx.scene.shape.Circle(16, Color.web(couleurPastille));
        pastille.getChildren().addAll(cercle, iconView(icone, 16));
        pastille.setAlignment(Pos.CENTER);
        HBox pastilleRow = new HBox(pastille);
        pastilleRow.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(libelle);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #888;");

        Label val = new Label(valeur);
        val.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        card.getChildren().addAll(pastilleRow, lbl, val);
        return card;
    }

    /**
     * Construit l'encart du graphe d'évolution avec une courbe par critère
     * et trois cases à cocher pour afficher ou masquer chacune.
     */
    private VBox buildChartBox() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        Label titre = new Label("Evolution des statistiques");
        titre.setFont(Font.font("Arial", FontWeight.NORMAL, 16));

        NumberAxis xAxis = new NumberAxis();
        xAxis.setTickUnit(1);
        xAxis.setMinorTickVisible(false);
        xAxis.setTickLabelFill(Color.web("#888"));
        // Pas de label ni de tickmark visible : épure type mockup.
        xAxis.setLabel(null);
        xAxis.setTickMarkVisible(false);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setTickLabelFill(Color.web("#888"));
        yAxis.setLabel(null);
        yAxis.setTickMarkVisible(false);

        chart = new AreaChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        // Cache la grille verticale, garde la grille horizontale claire.
        chart.setVerticalGridLinesVisible(false);
        chart.setHorizontalZeroLineVisible(false);
        chart.setStyle(
                "-fx-background-color: transparent;"
                        + " CHART_COLOR_1: " + COULEUR_CO2 + ";"
                        + " CHART_COLOR_1_TRANS_20: derive(" + COULEUR_CO2 + ", 70%);");
        chart.lookupAll(".chart-plot-background").forEach(n -> n.setStyle("-fx-background-color: transparent;"));
        VBox.setVgrow(chart, Priority.ALWAYS);

        // Une série par critère ; l'axe X est l'indice du trajet dans
        // l'historique (du plus ancien au plus récent).
        seriePrix = new XYChart.Series<>();
        serieCo2 = new XYChart.Series<>();
        serieTemps = new XYChart.Series<>();

        for (int i = 0; i < historique.size(); i++) {
            // L'historique est stocké du plus récent au plus ancien : on
            // inverse pour que le graphe se lise chronologiquement.
            TrajetData td = historique.get(historique.size() - 1 - i);
            seriePrix.getData().add(new XYChart.Data<>(i, td.voyage.coutTotal(TypeCout.PRIX)));
            serieCo2.getData().add(new XYChart.Data<>(i, td.voyage.coutTotal(TypeCout.CO2)));
            serieTemps.getData().add(new XYChart.Data<>(i, td.voyage.coutTotal(TypeCout.TEMPS)));
        }

        // Cases à cocher pour afficher / masquer chaque courbe.
        CheckBox cbPrix = buildStyledCheckBox("Prix (€)", COULEUR_PRIX);
        CheckBox cbCo2 = buildStyledCheckBox("CO2 (kg)", COULEUR_CO2);
        CheckBox cbTemps = buildStyledCheckBox("Temps (min)", COULEUR_TEMPS);
        cbCo2.setSelected(true);

        cbPrix.setOnAction(e -> toggleSerie(cbPrix.isSelected(), seriePrix, COULEUR_PRIX));
        cbCo2.setOnAction(e -> toggleSerie(cbCo2.isSelected(), serieCo2, COULEUR_CO2));
        cbTemps.setOnAction(e -> toggleSerie(cbTemps.isSelected(), serieTemps, COULEUR_TEMPS));

        HBox checks = new HBox(20, cbPrix, cbCo2, cbTemps);
        checks.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(titre, checks, chart);

        // Affichage initial : CO2 seul, comme la case cochée.
        toggleSerie(true, serieCo2, COULEUR_CO2);

        return box;
    }

    /**
     * Construit une case à cocher dont le libellé et la case prennent la
     * couleur de la courbe associée quand elle est sélectionnée.
     */
    private CheckBox buildStyledCheckBox(String label, String couleur) {
        CheckBox cb = new CheckBox(label);
        appliquerStyleCheckBox(cb, couleur);
        cb.selectedProperty().addListener((obs, o, n) -> appliquerStyleCheckBox(cb, couleur));
        return cb;
    }

    /**
     * Applique le style de la case à cocher en fonction de son état sélectionné
     * et de la couleur de la courbe associée.
     */
    private void appliquerStyleCheckBox(CheckBox cb, String couleur) {
        boolean sel = cb.isSelected();
        String textColor = sel ? couleur : "#888";
        String weight = sel ? "bold" : "normal";
        cb.setStyle(
                "-fx-text-fill: " + textColor + ";"
                        + "-fx-mark-color: white;"
                        + "-fx-font-family: 'Arial';"
                        + "-fx-font-size: 13px;"
                        + "-fx-font-weight: " + weight + ";"
                        + "-fx-cursor: hand;");
        // Le node .box n'est disponible qu'après le passage du layout.
        javafx.application.Platform.runLater(() -> {
            javafx.scene.Node box = cb.lookup(".box");
            if (box != null) {
                box.setStyle(sel
                        ? "-fx-background-color: " + couleur + ";"
                                + "-fx-background-radius: 4;"
                                + "-fx-border-color: " + couleur + ";"
                                + "-fx-border-radius: 4;"
                        : "-fx-background-color: white;"
                                + "-fx-background-radius: 4;"
                                + "-fx-border-color: #BDBDBD;"
                                + "-fx-border-radius: 4;");
            }
        });
    }

    /**
     * Ajoute ou retire une série du graphe et lui applique sa couleur (ligne
     * pleine + remplissage dégradé sous la courbe).
     */
    private void toggleSerie(boolean visible, XYChart.Series<Number, Number> serie, String couleur) {
        if (visible) {
            if (!chart.getData().contains(serie)) {
                chart.getData().add(serie);
                // Le node de la série n'existe qu'après le passage du layout.
                javafx.application.Platform.runLater(() -> appliquerStyleSerie(serie, couleur));
            }
        } else {
            chart.getData().remove(serie);
        }
    }

    /**
     * Applique la couleur de la ligne et du dégradé de remplissage sur une
     * série de l'AreaChart.
     */
    private void appliquerStyleSerie(XYChart.Series<Number, Number> serie, String couleur) {
        if (serie.getNode() == null)
            return;
        // .chart-series-area-line : la ligne supérieure.
        javafx.scene.Node ligne = serie.getNode().lookup(".chart-series-area-line");
        if (ligne != null) {
            ligne.setStyle("-fx-stroke: " + couleur + "; -fx-stroke-width: 2.5;");
        }
        // .chart-series-area-fill : la zone remplie sous la courbe.
        javafx.scene.Node fill = serie.getNode().lookup(".chart-series-area-fill");
        if (fill != null) {
            fill.setStyle(
                    "-fx-fill: linear-gradient(to bottom, derive(" + couleur + ", 60%) 0%, "
                            + "transparent 100%);"
                            + "-fx-stroke: transparent;");
        }
    }

    /**
     * Construit l'encart du donut de CO2 évité, avec le message associé.
     * Le pourcentage compare le CO2 réellement émis au CO2 qu'auraient émis
     * les pires trajets proposés lors de chaque recherche.
     */
    private VBox buildDonutBox(double totalCo2, double totalCo2Pire) {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        box.setAlignment(Pos.TOP_CENTER);
        box.setPrefWidth(300);
        box.setMinWidth(300);

        double co2Evite = Math.max(0, totalCo2Pire - totalCo2);
        int pourcentage = 0;
        if (totalCo2Pire > 0) {
            pourcentage = (int) Math.round(co2Evite / totalCo2Pire * 100);
        }

        // Donut dessiné avec deux arcs au même rayon et à la même épaisseur :
        // vert pour la part évitée, rouge pour la part émise. Le rouge ne
        // dessine QUE le segment manquant pour éviter toute fuite d'anti-
        // aliasing sous le vert. Caps arrondis pour la transition douce.
        StackPane donut = new StackPane();
        double rayon = 95;
        double strokeWidth = 24;
        double angleVert = 360.0 * pourcentage / 100.0;
        double angleRouge = 360.0 - angleVert;

        Arc arcRouge = new Arc(0, 0, rayon, rayon, 90 - angleVert, -angleRouge);
        arcRouge.setType(ArcType.OPEN);
        arcRouge.setFill(Color.TRANSPARENT);
        arcRouge.setStroke(Color.web("#8B1A1A"));
        arcRouge.setStrokeWidth(strokeWidth);
        arcRouge.setStrokeLineCap(StrokeLineCap.ROUND);

        Arc arcVert = new Arc(0, 0, rayon, rayon, 90, -angleVert);
        arcVert.setType(ArcType.OPEN);
        arcVert.setFill(Color.TRANSPARENT);
        arcVert.setStroke(Color.web("#1B5E20"));
        arcVert.setStrokeWidth(strokeWidth);
        arcVert.setStrokeLineCap(StrokeLineCap.ROUND);

        // Les deux arcs n'ont pas les mêmes bounds (caps arrondis qui
        // dépassent à des endroits différents). On les regroupe pour qu'ils
        // soient centrés ensemble dans la StackPane plutôt qu'individuellement.
        javafx.scene.Group ringGroup = new javafx.scene.Group(arcRouge, arcVert);

        Label pct = new Label(pourcentage + " %");
        pct.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        pct.setStyle("-fx-text-fill: #222;");
        Label sousTitre = new Label("kg CO2 évité");
        sousTitre.setStyle("-fx-font-size: 12px; -fx-text-fill: #888;");
        VBox centre = new VBox(2, pct, sousTitre);
        centre.setAlignment(Pos.CENTER);

        donut.getChildren().addAll(ringGroup, centre);
        donut.setMinSize(rayon * 2 + 40, rayon * 2 + 40);
        donut.setMaxSize(rayon * 2 + 40, rayon * 2 + 40);

        Label message = new Label(String.format(
                "Vous avez permis, grâce à vos choix de trajets, d'éviter %d%% "
                        + "des émissions de CO2 possibles. Cela représente %.0f kg de CO2, "
                        + "félicitations !",
                pourcentage, co2Evite));
        message.setWrapText(true);
        message.setTextAlignment(TextAlignment.CENTER);
        message.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        box.getChildren().addAll(donut, message);
        return box;
    }

    private ImageView iconView(Image img, double size) {
        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        return iv;
    }
}
