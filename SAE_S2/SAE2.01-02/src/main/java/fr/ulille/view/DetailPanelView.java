package fr.ulille.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

import java.util.List;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Vue détaillée d'un voyage : timeline verticale segment par segment et
 * bouton de validation qui ajoute le trajet à l'historique.
 *
 * @author Mathias Thiebaut &amp; Lucas Dubois
 * @version 1.0
 */
public class DetailPanelView extends PanelView {

    private final MainView mainView;
    private final Voyage voyage;
    private final TrajetData trajetData;

    private Image imgEuro;
    private Image imgCo2;
    private Image imgClock;
    private Image imgBack;
    private Image imgTrain;
    private Image imgPlane;
    private Image imgBus;

    /**
     * Construit le panneau de détail d'un voyage.
     *
     * @param mainView   la vue mère
     * @param voyage     le voyage à détailler
     * @param trajetData les données associées (marquage validé/favori)
     */
    public DetailPanelView(MainView mainView, Voyage voyage, TrajetData trajetData) {
        super(10);
        this.mainView = mainView;
        this.voyage = voyage;
        this.trajetData = trajetData;
        chargerIcones();
        initComponent();
    }

    @Override
    public Parent getRoot() {
        return this;
    }

    private Image chargerIcone(String nom) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + nom));
    }

    private void chargerIcones() {
        imgEuro = chargerIcone("euro.png");
        imgCo2 = chargerIcone("co2.png");
        imgClock = chargerIcone("clock.png");
        imgBack = chargerIcone("arrow_left.png");
        imgTrain = chargerIcone("train.png");
        imgPlane = chargerIcone("avion.png");
        imgBus = chargerIcone("autobus.png");
    }

    /**
     * Construit le panneau : en-tête (flèche retour + titre), séparateur,
     * timeline dans un ScrollPane et bouton de validation en bas.
     */
    private void initComponent() {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        this.setPadding(new Insets(30));
        this.setPrefSize(434, 879);
        this.setMaxSize(434, 879);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 12, 0, 0));

        ImageView backIcon = new ImageView(imgBack);
        backIcon.setFitWidth(20);
        backIcon.setFitHeight(20);
        backIcon.setPreserveRatio(true);
        backIcon.setPickOnBounds(true);
        backIcon.setStyle("-fx-cursor: hand;");
        backIcon.setOnMouseClicked(e -> mainView.showResultats());

        Label title = new Label("Détails du trajet");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #222;");

        header.getChildren().addAll(backIcon, title);

        Region sep = new Region();
        sep.setMinHeight(1.5);
        sep.setPrefHeight(1.5);
        sep.setMaxHeight(1.5);
        sep.setStyle("-fx-background-color: #333;");
        HBox sepWrapper = new HBox(sep);
        HBox.setHgrow(sep, Priority.ALWAYS);
        sepWrapper.setPadding(new Insets(0, 12, 0, 0));

        VBox timeline = construireTimeline();
        timeline.setPadding(new Insets(0, 4, 0, 4));

        ScrollPane scrollPane = new ScrollPane(timeline);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: white; -fx-background-color: white; -fx-border-color: transparent; -fx-padding: 0;");
        scrollPane.setMinHeight(0);
        scrollPane.setPrefHeight(0);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Button validateBtn = new Button("Valider ce trajet");
        validateBtn.setMaxWidth(Double.MAX_VALUE);
        String btnStyle = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand;";
        String btnHover = "-fx-background-color: #388E3C; -fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand;";
        validateBtn.setStyle(btnStyle);
        validateBtn.setOnMouseEntered(e -> validateBtn.setStyle(btnHover));
        validateBtn.setOnMouseExited(e -> validateBtn.setStyle(btnStyle));
        validateBtn.setOnAction(e -> {
            if (trajetData != null) {
                trajetData.valide = true;
                mainView.ajouterHistorique(trajetData);
            }
            mainView.showResultats();
        });
        HBox btnWrapper = new HBox(validateBtn);
        HBox.setHgrow(validateBtn, Priority.ALWAYS);
        btnWrapper.setPadding(new Insets(8, 12, 4, 0));

        this.getChildren().addAll(header, sepWrapper, scrollPane, btnWrapper);

        // Ajuste le padding selon la visibilité de la barre de scroll, sinon
        // le contenu chevauche la barre ou laisse un vide sur le côté.
        javafx.application.Platform.runLater(() -> {
            ScrollBar vbar = (ScrollBar) scrollPane.lookup(".scroll-bar:vertical");
            if (vbar != null) {
                vbar.visibleProperty().addListener((obs, old, visible) -> {
                    timeline.setPadding(visible
                            ? new Insets(0, 4, 0, 4)
                            : new Insets(0, 12, 0, 4));
                });
                timeline.setPadding(vbar.isVisible()
                        ? new Insets(0, 4, 0, 4)
                        : new Insets(0, 12, 0, 4));
            }
        });
    }

    /**
     * Construit la timeline verticale du voyage : une étape par arête, avec
     * la ville de départ, une barre colorée (ou des pointillés pour les
     * correspondances), l'icône du transport et les coûts associés.
     *
     * @return la VBox à insérer dans le ScrollPane
     */
    private VBox construireTimeline() {
        VBox timeline = new VBox(0);
        List<Arete> aretes = voyage.getAretes();

        for (int i = 0; i < aretes.size(); i++) {
            Arete a = aretes.get(i);
            String from = ((Ville) a.getDepart()).getName();
            String to = ((Ville) a.getArrivee()).getName();
            // Même ville de base => correspondance interne entre deux modalités.
            boolean estCorrespondance = from.split("-")[0].equals(to.split("-")[0]);

            Color couleur;
            if (estCorrespondance) {
                couleur = Color.web("#2e7d32");
            } else {
                couleur = getCouleurMode(a.getModalite());
            }

            Label cityLabel = new Label(from);
            cityLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333;");
            VBox.setMargin(cityLabel, new Insets(2, 0, 2, 0));
            timeline.getChildren().add(cityLabel);

            HBox segRow = new HBox(14);
            segRow.setPadding(new Insets(0, 0, 0, 2));

            VBox lineCol = new VBox(0);
            lineCol.setAlignment(Pos.TOP_CENTER);
            lineCol.setMinWidth(16);
            lineCol.setPrefWidth(16);

            VBox infoCol = new VBox(6);
            infoCol.setPadding(new Insets(6, 0, 8, 0));

            if (estCorrespondance) {
                // Pointillés pour matérialiser le changement de modalité.
                VBox dots = new VBox(5);
                dots.setAlignment(Pos.CENTER);
                dots.setPadding(new Insets(4, 0, 4, 0));
                for (int d = 0; d < 4; d++) {
                    Circle c = new Circle(3, couleur);
                    dots.getChildren().add(c);
                }
                lineCol.getChildren().add(dots);
            } else {
                Rectangle bar = new Rectangle(4, 65);
                bar.setFill(couleur);
                bar.setArcWidth(2);
                bar.setArcHeight(2);
                VBox.setMargin(bar, new Insets(2, 0, 2, 0));
                lineCol.getChildren().add(bar);

                Image icone = getIconeMode(a.getModalite());
                if (icone != null) {
                    ImageView transportIv = new ImageView(icone);
                    transportIv.setFitWidth(28);
                    transportIv.setFitHeight(28);
                    transportIv.setPreserveRatio(true);
                    infoCol.getChildren().add(transportIv);
                }
            }

            Polygon arrow = new Polygon(0, 0, 14, 0, 7, 9);
            arrow.setFill(couleur);
            VBox.setMargin(arrow, new Insets(2, 0, 0, 0));
            lineCol.getChildren().add(arrow);

            HBox infoRow = new HBox(5);
            infoRow.setAlignment(Pos.CENTER_LEFT);

            Label prixLabel = new Label(a.getPrice() + " €");
            prixLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");
            prixLabel.setMinWidth(Region.USE_PREF_SIZE);

            ImageView euroIv = iconView(imgEuro, 12);
            ImageView co2Iv = iconView(imgCo2, 16);

            Label co2Label = new Label(String.format("%.2f kg", a.getCo2()));
            co2Label.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");
            co2Label.setMinWidth(Region.USE_PREF_SIZE);

            ImageView clockIv = iconView(imgClock, 14);

            Label dureeLabel = new Label(a.getDuree() + " min");
            dureeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #333;");
            dureeLabel.setMinWidth(Region.USE_PREF_SIZE);

            infoRow.getChildren().addAll(prixLabel, euroIv, co2Iv, co2Label, clockIv, dureeLabel);
            infoCol.getChildren().add(infoRow);

            segRow.getChildren().addAll(lineCol, infoCol);
            timeline.getChildren().add(segRow);
        }

        if (!aretes.isEmpty()) {
            Arete derniere = aretes.get(aretes.size() - 1);
            Label lastCity = new Label(((Ville) derniere.getArrivee()).getName());
            lastCity.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333;");
            VBox.setMargin(lastCity, new Insets(2, 0, 0, 0));
            timeline.getChildren().add(lastCity);
        }

        return timeline;
    }

    /** @return l'icône associée à la modalité (train par défaut) */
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
    private Color getCouleurMode(ModaliteTransport mode) {
        if (mode == ModaliteTransport.TRAIN)
            return Color.web("#8BC34A");
        if (mode == ModaliteTransport.AVION)
            return Color.ORANGE;
        if (mode == ModaliteTransport.BUS)
            return Color.web("#42A5F5");
        return Color.GRAY;
    }

    private ImageView iconView(Image img, double size) {
        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        return iv;
    }
}
