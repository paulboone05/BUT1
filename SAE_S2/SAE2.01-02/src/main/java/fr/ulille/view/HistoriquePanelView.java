package fr.ulille.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Panneau Historique &amp; Favoris à deux onglets. Cliquer sur une carte rouvre
 * la vue détail du trajet correspondant.
 *
 * @author Mathias Thiebaut
 * @version 1.0
 */
public class HistoriquePanelView extends PanelView {

    private static final double PANEL_WIDTH = 320;

    private final MainView mainView;
    private final List<TrajetData> historique;
    private final List<TrajetData> favoris;
    private Image imgBack, imgEuro, imgCo2, imgClock, imgSeparator, imgBookmark, imgBookmarkFilled, imgLeaf, imgChart;
    // false = onglet "Tous", true = onglet "Favoris"
    private boolean showFavoris;
    private VBox cardList;

    /**
     * Construit le panneau Historique / Favoris.
     *
     * @param mainView   la vue mère
     * @param historique liste partagée des trajets validés
     * @param favoris    liste partagée des favoris
     */
    public HistoriquePanelView(MainView mainView, List<TrajetData> historique, List<TrajetData> favoris) {
        super(10);
        this.mainView = mainView;
        this.historique = historique;
        this.favoris = favoris;
        initIcons();
        initComponent();
    }

    private Image loadIcon(String name) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + name));
    }

    private void initIcons() {
        imgBack = loadIcon("arrow_left.png");
        imgEuro = loadIcon("euro.png");
        imgCo2 = loadIcon("co2.png");
        imgClock = loadIcon("clock.png");
        imgSeparator = loadIcon("small_horizontal_separator.png");
        imgBookmark = loadIcon("favori.png");
        imgBookmarkFilled = loadIcon("favori_filled.png");
        imgLeaf = loadIcon("leaf.png");
        imgChart = loadIcon("chart.png");
    }

    @Override
    public Parent getRoot() {
        return this;
    }

    private void initComponent() {
        this.setStyle(
                "-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0);");
        this.setPadding(new Insets(30));
        this.setPrefSize(434, 879);
        this.setMaxSize(434, 879);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 12, 0, 0));

        ImageView backIcon = iconView(imgBack, 20);
        backIcon.setPickOnBounds(true);
        backIcon.setStyle("-fx-cursor: hand;");
        backIcon.setOnMouseClicked(e -> mainView.showResultats());

        Label title = new Label("Historique des trajets");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #222;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ImageView statsBtn = iconView(imgChart, 22);
        statsBtn.setPickOnBounds(true);
        statsBtn.setStyle("-fx-cursor: hand;");
        statsBtn.setOnMouseClicked(e -> mainView.showStatistiques());

        header.getChildren().addAll(backIcon, title, spacer, statsBtn);

        HBox tabBar = new HBox(0);
        tabBar.setPadding(new Insets(0, 12, 0, 0));

        Button tabTous = new Button("Tous");
        Button tabFavoris = new Button("Favoris");
        HBox.setHgrow(tabTous, Priority.ALWAYS);
        HBox.setHgrow(tabFavoris, Priority.ALWAYS);
        tabTous.setMaxWidth(Double.MAX_VALUE);
        tabFavoris.setMaxWidth(Double.MAX_VALUE);

        String activeTab = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 13px;"
                + "-fx-font-weight: bold; -fx-background-radius: 0; -fx-cursor: hand; -fx-padding: 8 0;";
        String inactiveTab = "-fx-background-color: #e0e0e0; -fx-text-fill: #333; -fx-font-size: 13px;"
                + "-fx-font-weight: bold; -fx-background-radius: 0; -fx-cursor: hand; -fx-padding: 8 0;";

        tabTous.setStyle(activeTab);
        tabFavoris.setStyle(inactiveTab);

        tabTous.setOnAction(e -> {
            showFavoris = false;
            tabTous.setStyle(activeTab);
            tabFavoris.setStyle(inactiveTab);
            refreshCards();
        });

        tabFavoris.setOnAction(e -> {
            showFavoris = true;
            tabFavoris.setStyle(activeTab);
            tabTous.setStyle(inactiveTab);
            refreshCards();
        });

        tabBar.getChildren().addAll(tabTous, tabFavoris);

        cardList = new VBox(0);
        cardList.setPadding(new Insets(2, 4, 2, 2));

        ScrollPane scrollPane = new ScrollPane(cardList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;"
                + "-fx-border-color: transparent; -fx-padding: 0;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        this.getChildren().addAll(header, tabBar, scrollPane);

        refreshCards();

        javafx.application.Platform.runLater(() -> {
            ScrollBar vbar = (ScrollBar) scrollPane.lookup(".scroll-bar:vertical");
            if (vbar != null) {
                vbar.visibleProperty().addListener((obs, old, visible) -> cardList.setPadding(visible
                        ? new Insets(2, 4, 2, 2)
                        : new Insets(2, 12, 2, 2)));
                cardList.setPadding(vbar.isVisible()
                        ? new Insets(2, 4, 2, 2)
                        : new Insets(2, 12, 2, 2));
            }
        });
    }

    /**
     * Reconstruit la liste de cartes selon l'onglet actif et le filtre par
     * mode. Affiche un message centré si la liste est vide.
     */
    private void refreshCards() {
        cardList.getChildren().clear();
        boolean first = true;

        List<TrajetData> source = showFavoris ? favoris : historique;
        for (TrajetData data : source) {
            if (!MainView.utiliseUniquementModesActifs(data.voyage, mainView.getModesActifs())) {
                continue;
            }
            if (!first) {
                Region sep = new Region();
                sep.setMinHeight(1);
                sep.setPrefHeight(1);
                sep.setStyle("-fx-background-color: #e0e0e0;");
                cardList.getChildren().add(sep);
            }
            first = false;

            cardList.getChildren().add(buildCard(data));
        }

        if (first) {
            Label empty = new Label(showFavoris ? "Aucun favori" : "Aucun trajet validé");
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #999;");
            empty.setPadding(new Insets(40, 0, 0, 0));
            HBox centered = new HBox(empty);
            centered.setAlignment(Pos.CENTER);
            cardList.getChildren().add(centered);
        }
    }

    @Override
    public void refreshFilter() {
        refreshCards();
    }

    /**
     * Construit une carte cliquable pour un trajet. Le clic sur le signet est
     * consommé pour ne pas ouvrir la vue détail.
     *
     * @param data les infos du trajet
     * @return la carte prête à insérer
     */
    private VBox buildCard(TrajetData data) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10, 8, 10, 8));

        HBox infos = new HBox(3);
        infos.setAlignment(Pos.CENTER);
        infos.getChildren().add(iconView(data.mainMode, 20));
        infos.getChildren().add(iconView(imgEuro, 12));
        Label prixLabel = new Label(data.prix);
        prixLabel.setMinWidth(Region.USE_PREF_SIZE);
        infos.getChildren().add(prixLabel);
        if (data.triangle != null)
            infos.getChildren().add(iconView(data.triangle, 10));
        infos.getChildren().add(iconView(imgSeparator, 10));
        infos.getChildren().add(iconView(imgCo2, 16));
        Label co2Label = new Label(data.co2);
        co2Label.setMinWidth(Region.USE_PREF_SIZE);
        infos.getChildren().add(co2Label);
        infos.getChildren().add(iconView(imgSeparator, 10));
        infos.getChildren().add(iconView(imgClock, 14));
        Label dureeLabel = new Label(data.duree);
        dureeLabel.setMinWidth(Region.USE_PREF_SIZE);
        infos.getChildren().add(dureeLabel);

        VBox itinBlock = buildItineraire(data.villes, data.modes);

        ImageView bookmark = new ImageView(data.favori ? imgBookmarkFilled : imgBookmark);
        bookmark.setFitWidth(18);
        bookmark.setFitHeight(18);
        bookmark.setPreserveRatio(true);
        bookmark.setPickOnBounds(true);
        bookmark.setStyle("-fx-cursor: hand;");
        bookmark.setOnMouseClicked(e -> {
            e.consume();
            if (data.favori) {
                data.favori = false;
                bookmark.setImage(imgBookmark);
                mainView.retirerFavori(data);
            } else {
                data.favori = true;
                bookmark.setImage(imgBookmarkFilled);
                mainView.ajouterFavori(data);
            }
            if (showFavoris) {
                refreshCards();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (data.eco) {
            StackPane bottomRow = new StackPane();
            bottomRow.setMaxWidth(Double.MAX_VALUE);
            ImageView leafIv = iconView(imgLeaf, 18);
            bottomRow.getChildren().addAll(leafIv, bookmark);
            StackPane.setAlignment(leafIv, Pos.CENTER);
            StackPane.setAlignment(bookmark, Pos.CENTER_RIGHT);
            card.getChildren().addAll(infos, itinBlock, bottomRow);
        } else {
            HBox bookmarkRow = new HBox(spacer, bookmark);
            bookmarkRow.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().addAll(infos, itinBlock, bookmarkRow);
        }

        card.setOnMouseClicked(e -> {
            mainView.afficherVoyage(data.voyage);
            DetailPanelView detail = new DetailPanelView(mainView, data.voyage, data);
            mainView.switchPanel(detail);
        });

        return card;
    }

    /**
     * Mini-représentation "Ville1 &gt; Ville2 &gt; Ville3" avec une icône de
     * transport sous chaque chevron. Largeur calculée dynamiquement pour
     * rester centrée.
     */
    private VBox buildItineraire(String[] villes, Image[] modes) {
        HBox row1 = new HBox();
        row1.setAlignment(Pos.CENTER);
        HBox row2 = new HBox();
        row2.setAlignment(Pos.CENTER);

        double totalWidth = 350;
        double chevronWidth = 25;
        double labelMaxWidth = (totalWidth - (villes.length - 1) * chevronWidth) / villes.length;

        for (int i = 0; i < villes.length; i++) {
            Label v = new Label(villes[i]);
            v.setAlignment(Pos.CENTER);
            v.setMinWidth(0);
            v.setPrefWidth(labelMaxWidth);
            v.setMaxWidth(labelMaxWidth);
            row1.getChildren().add(v);

            Region empty = new Region();
            empty.setMinWidth(0);
            empty.setPrefWidth(labelMaxWidth);
            empty.setMaxWidth(labelMaxWidth);
            row2.getChildren().add(empty);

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

    /** Petit utilitaire pour fabriquer une ImageView de taille fixée. */
    private ImageView iconView(Image img, double size) {
        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        return iv;
    }
}
