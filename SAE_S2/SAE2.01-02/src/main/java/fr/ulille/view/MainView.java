package fr.ulille.view;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;

import com.sothawo.mapjfx.Coordinate;
import com.sothawo.mapjfx.CoordinateLine;
import com.sothawo.mapjfx.MapType;

import fr.ulille.modele.Voyage;
import com.sothawo.mapjfx.MapView;
import com.sothawo.mapjfx.Marker;

import fr.ulille.controller.MapController;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.exception.VilleInexistanteException;
import fr.ulille.modele.MoteurRecherche;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyageur;
import fr.ulille.modele.VilleMap;
import fr.ulille.modele.TypeCout;
import fr.ulille.util.Normalisation;
import fr.ulille.util.TrajetStorage;
import fr.ulille.util.VilleMapParser;
import fr.ulille.modele.Arete;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/**
 * Vue principale de l'application JavaFX. Affiche la carte et le panneau
 * actuellement actif par-dessus.
 *
 * <p>
 * Conserve aussi l'état global qui doit persister entre les panneaux :
 * sélection courante, modes de transport actifs, favoris, historique et
 * derniers critères de recherche.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class MainView {

    private final String[] VILLES = {
            "Paris", "Lille", "Rouen", "Reims", "Dijon", "Lyon", "Nantes",
            "Rennes", "Bordeaux", "Strasbourg", "Clermont-Ferrand", "Le Havre",
            "Brest", "Toulouse", "Montpellier", "Nice", "Marseille",
            "Grenoble", "Nancy", "Saint-Étienne"
    };

    private MoteurRecherche moteur;
    private MapController mapController;
    private MapView mapView;

    private StackPane root;
    private AnchorPane overlay;

    private Map<String, Coordinate> villes = new HashMap<>();
    private List<CoordinateLine> routes = new ArrayList<>();
    private List<Marker> markers = new ArrayList<>();

    private PanelView currentPanel;
    private PreferencesPanelView preferencesPanel;
    private ResultatsPanelView resultatsPanel;

    private static final Path DOSSIER_DONNEES = Paths.get(System.getProperty("user.home"), ".f2");
    private static final Path FICHIER_FAVORIS = DOSSIER_DONNEES.resolve("favoris.ser");
    private static final Path FICHIER_HISTORIQUE = DOSSIER_DONNEES.resolve("historique.ser");

    private final TrajetDataFactory trajetFactory = new TrajetDataFactory();
    private final List<TrajetData> favoris = new ArrayList<>();
    private final List<TrajetData> historique = new ArrayList<>();

    // Conservés ici (et pas dans les panneaux) pour survivre au changement de
    // panneau.
    private final List<Voyage> selectedVoyages = new ArrayList<>();
    private final List<ModaliteTransport> modesActifs = new ArrayList<>();

    // Mémoire de la dernière recherche pour pouvoir la rejouer en ne changeant
    // que les villes.
    private String lastDepart, lastArrivee;
    private double lastPoidsTemps, lastPoidsCo2, lastPoidsPrix;
    private double lastMinTemps, lastMaxTemps, lastMinCo2, lastMaxCo2, lastMinPrix, lastMaxPrix;
    private boolean critereDisponible = false;

    /**
     * Initialise le moteur de recherche, la carte, le panneau Préférences par
     * défaut et la barre des filtres par mode. Recharge les favoris et
     * l'historique si la sauvegarde existe.
     */
    public MainView() {
        root = new StackPane();

        modesActifs.add(ModaliteTransport.AVION);
        modesActifs.add(ModaliteTransport.TRAIN);
        modesActifs.add(ModaliteTransport.BUS);

        try {
            moteur = new MoteurRecherche();
        } catch (IOException ioe) {
            System.err.println("Erreur de lecture des fichiers : " + ioe.getMessage());
        } catch (DonneeInvalideException die) {
            System.err.println("Erreur dans les données : " + die.getMessage());
        }

        VilleMapParser vmp = new VilleMapParser("/fr/ulille/data/coordonees.csv");

        mapView = new MapView();
        // MapJFX initialise sa MapView de manière asynchrone : on attend le
        // callback avant d'y poser les villes.
        mapView.initializedProperty().addListener((obs, oldVal, initialized) -> {
            if (initialized) {
                mapView.setMapType(MapType.OSM);

                Platform.runLater(() -> {
                    for (String ville : VILLES) {
                        VilleMap villeMap = vmp.getCity(ville);
                        if (villeMap == null) {
                            System.out.println("Aucune coordonnée pour la ville : " + ville);
                            continue;
                        }
                        Coordinate cos = new Coordinate(villeMap.getLat(), villeMap.getLon());
                        villes.put(ville, cos);
                    }

                    Coordinate paris = new Coordinate(48.8566, 2.3522);
                    mapView.setCenter(paris);
                    mapView.setZoom(6);

                    mapController = new MapController(mapView, villes);
                });
            }
        });
        mapView.initialize();

        System.out.println("MapView initialisée");

        preferencesPanel = new PreferencesPanelView(this);

        overlay = new AnchorPane();
        // Sans cette ligne, l'overlay capterait les clics sur les zones vides
        // et empêcherait l'interaction avec la carte.
        overlay.setPickOnBounds(false);
        overlay.getChildren().add(preferencesPanel);
        AnchorPane.setTopAnchor(preferencesPanel, 20.0);
        AnchorPane.setLeftAnchor(preferencesPanel, 50.0);
        AnchorPane.setBottomAnchor(preferencesPanel, 20.0);
        currentPanel = preferencesPanel;

        HBox filterBar = buildFilterBar();
        overlay.getChildren().add(filterBar);
        AnchorPane.setTopAnchor(filterBar, 20.0);
        // 50 (offset gauche du panel) + 434 (largeur du panel) + 20 (marge).
        AnchorPane.setLeftAnchor(filterBar, 504.0);

        this.root.getChildren().addAll(mapView, overlay);

        chargerDonnees();
    }

    /**
     * Renvoie la racine JavaFX de la vue principale.
     *
     * @return la racine JavaFX à insérer dans la scène
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Remplace le panneau actuellement affiché par un autre, avec le même
     * ancrage.
     *
     * @param newPanel le panneau à afficher
     */
    public void switchPanel(PanelView newPanel) {
        if (currentPanel != null) {
            overlay.getChildren().remove(currentPanel);
        }
        overlay.getChildren().add(newPanel);
        AnchorPane.setTopAnchor(newPanel, 20.0);
        AnchorPane.setLeftAnchor(newPanel, 50.0);
        AnchorPane.setBottomAnchor(newPanel, 20.0);
        currentPanel = newPanel;
    }

    /** Affiche le panneau Préférences. */
    public void showPreferences() {
        switchPanel(preferencesPanel);
    }

    /**
     * Affiche le panneau Résultats avec la liste de voyages donnée. Restaure
     * la sélection précédente sur la carte.
     *
     * @param voyages les voyages à afficher
     */
    public void showResultats(List<Voyage> voyages) {
        resultatsPanel = new ResultatsPanelView(this, voyages, lastDepart, lastArrivee);
        switchPanel(resultatsPanel);
        resultatsPanel.restoreMapSelection();
    }

    /**
     * Renvoie les voyages actuellement sélectionnés.
     *
     * @return les voyages actuellement sélectionnés (affichés sur la carte)
     */
    public List<Voyage> getSelectedVoyages() {
        return selectedVoyages;
    }

    /**
     * Renvoie les modes de transport actifs.
     *
     * @return les modes de transport actifs dans la barre de filtres
     */
    public List<ModaliteTransport> getModesActifs() {
        return modesActifs;
    }

    /**
     * Vérifie qu'un voyage n'utilise que des modes parmi ceux fournis.
     * Les correspondances internes (deux arêtes dans la même ville, ex.
     * {@code Paris-TRAIN -> Paris-AVION}) sont ignorées du test.
     *
     * @param v     le voyage
     * @param modes les modes autorisés
     * @return true si le voyage passe le filtre
     */
    public static boolean utiliseUniquementModesActifs(Voyage v, List<ModaliteTransport> modes) {
        if (v == null)
            return false;
        for (Arete a : v.getAretes()) {
            String from = ((Ville) a.getDepart()).getName();
            String to = ((Ville) a.getArrivee()).getName();
            // Même ville de base des deux côtés => correspondance interne.
            if (from.split("-")[0].equals(to.split("-")[0]))
                continue;
            ModaliteTransport m = a.getModalite();
            if (m != null && !modes.contains(m))
                return false;
        }
        return true;
    }

    private Image loadIcon(String name) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + name));
    }

    /**
     * Construit la barre flottante avec les trois boutons-filtres Avion /
     * Train / Bus.
     *
     * @return la HBox prête à être ancrée sur l'overlay
     */
    private HBox buildFilterBar() {
        Image imgPlane = loadIcon("avion.png");
        Image imgTrain = loadIcon("train.png");
        Image imgBus = loadIcon("autobus.png");

        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(8, 12, 8, 12));
        bar.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 30;"
                + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 2);");

        bar.getChildren().addAll(
                buildModeButton(ModaliteTransport.AVION, "Avion", imgPlane, "#FFA726"),
                buildModeButton(ModaliteTransport.TRAIN, "Train", imgTrain, "#8BC34A"),
                buildModeButton(ModaliteTransport.BUS, "Bus", imgBus, "#42A5F5"));
        return bar;
    }

    /**
     * Construit un bouton-filtre pour un mode donné. Le clic bascule l'état
     * et notifie le panneau actif.
     *
     * @param mode          le mode de transport
     * @param texte         le libellé du bouton
     * @param icone         l'icône à droite du libellé
     * @param couleurActive la couleur de fond quand le mode est actif
     * @return le bouton sous forme de HBox
     */
    private HBox buildModeButton(ModaliteTransport mode, String texte, Image icone, String couleurActive) {
        Label lbl = new Label(texte);
        ImageView iv = new ImageView(icone);
        iv.setFitWidth(18);
        iv.setFitHeight(18);
        iv.setPreserveRatio(true);

        HBox btn = new HBox(6, lbl, iv);
        btn.setAlignment(Pos.CENTER);

        appliquerStyleBouton(btn, lbl, iv, modesActifs.contains(mode), couleurActive);

        btn.setOnMouseClicked(e -> {
            // remove renvoie false si l'élément n'était pas là : dans ce cas on l'ajoute.
            if (!modesActifs.remove(mode)) {
                modesActifs.add(mode);
            }
            appliquerStyleBouton(btn, lbl, iv, modesActifs.contains(mode), couleurActive);
            if (currentPanel != null)
                currentPanel.refreshFilter();
        });

        return btn;
    }

    /**
     * Applique le style actif/inactif sur un bouton-filtre.
     */
    private void appliquerStyleBouton(HBox btn, Label lbl, ImageView iv, boolean actif, String couleurActive) {
        String bg = actif ? couleurActive : "#BDBDBD";
        String fg = actif ? "white" : "#757575";
        btn.setStyle("-fx-background-color: " + bg + ";"
                + "-fx-background-radius: 18;"
                + "-fx-padding: 6 14 6 14;"
                + "-fx-cursor: hand;");
        lbl.setStyle("-fx-text-fill: " + fg + "; -fx-font-weight: bold; -fx-font-size: 13;");
        iv.setOpacity(actif ? 1.0 : 0.5);
    }

    /**
     * Revient au panneau Résultats déjà existant, ou en crée un vide si aucune
     * recherche n'a encore été faite.
     */
    public void showResultats() {
        if (resultatsPanel != null) {
            resultatsPanel.rafraichirFavoris();
            switchPanel(resultatsPanel);
            resultatsPanel.restoreMapSelection();
        } else {
            showResultats(new ArrayList<>());
        }
    }

    /** Affiche le panneau Historique / Favoris. */
    public void showHistorique() {
        HistoriquePanelView histoPanel = new HistoriquePanelView(this, historique, favoris);
        switchPanel(histoPanel);
    }

    /** Affiche le panneau des statistiques calculées depuis l'historique. */
    public void showStatistiques() {
        StatistiquesPanelView statsPanel = new StatistiquesPanelView(this, historique);
        switchPanel(statsPanel);
    }

    /** Masque tous les marqueurs de la carte. */
    public void clearMap() {
        for (Marker m : markers) {
            m.setVisible(false);
        }
    }

    /**
     * Lance une recherche complète. Conserve les critères pour pouvoir les
     * rejouer ensuite via {@link #rechercher(String, String)}.
     *
     * @param depart     ville de départ
     * @param arrivee    ville d'arrivée
     * @param poidsTemps poids du critère temps
     * @param poidsCo2   poids du critère CO2
     * @param poidsPrix  poids du critère prix
     * @param minTemps   borne min temps
     * @param maxTemps   borne max temps
     * @param minCo2     borne min CO2
     * @param maxCo2     borne max CO2
     * @param minPrix    borne min prix
     * @param maxPrix    borne max prix
     */
    public void rechercher(String depart, String arrivee, double poidsTemps, double poidsCo2, double poidsPrix,
            double minTemps, double maxTemps, double minCo2, double maxCo2, double minPrix, double maxPrix) {

        this.lastDepart = depart;
        this.lastArrivee = arrivee;
        this.lastPoidsTemps = poidsTemps;
        this.lastPoidsCo2 = poidsCo2;
        this.lastPoidsPrix = poidsPrix;
        this.lastMinTemps = minTemps;
        this.lastMaxTemps = maxTemps;
        this.lastMinCo2 = minCo2;
        this.lastMaxCo2 = maxCo2;
        this.lastMinPrix = minPrix;
        this.lastMaxPrix = maxPrix;
        this.critereDisponible = true;

        try {
            // L'IHM affiche "Saint-Étienne" mais les données sont sans accent.
            String departProg = Normalisation.sansAccent(depart);
            String arriveeProg = Normalisation.sansAccent(arrivee);

            Voyageur voyageur = new Voyageur("Utilisateur", poidsTemps, poidsCo2, poidsPrix);
            List<Voyage> voyages = moteur.rechercher(voyageur, departProg, arriveeProg, minTemps, maxTemps, minCo2,
                    maxCo2, minPrix, maxPrix);
            showResultats(voyages);

        } catch (VilleInexistanteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Relance la dernière recherche en ne changeant que les villes.
     * N'a aucun effet si aucune recherche n'a encore été lancée.
     *
     * @param depart  nouvelle ville de départ
     * @param arrivee nouvelle ville d'arrivée
     */
    public void rechercher(String depart, String arrivee) {
        if (!critereDisponible)
            return;
        rechercher(depart, arrivee,
                lastPoidsTemps, lastPoidsCo2, lastPoidsPrix,
                lastMinTemps, lastMaxTemps, lastMinCo2, lastMaxCo2, lastMinPrix, lastMaxPrix);
    }

    /**
     * Dessine un voyage sur la carte (efface le précédent).
     *
     * @param voyage le voyage à afficher
     */
    public void afficherVoyage(Voyage voyage) {
        if (mapController != null) {
            mapController.afficherTrajet(voyage);
        }
    }

    /**
     * Renvoie le contrôleur de la carte.
     *
     * @return le contrôleur de la carte, ou null tant que la carte n'est pas
     *         initialisée
     */
    public MapController getMapController() {
        return this.mapController;
    }

    // ===================== Favoris & Historique (persistance)
    // =====================

    /**
     * Renvoie la liste partagée des favoris.
     *
     * @return la liste des favoris
     */
    public List<TrajetData> getFavoris() {
        return favoris;
    }

    /**
     * Renvoie la liste partagée de l'historique.
     *
     * @return la liste de l'historique
     */
    public List<TrajetData> getHistorique() {
        return historique;
    }

    /**
     * Indique si un voyage est déjà dans les favoris.
     *
     * @param voyage le voyage testé
     * @return true s'il est présent
     */
    public boolean estFavori(Voyage voyage) {
        if (voyage == null)
            return false;
        for (TrajetData td : favoris) {
            if (td.voyage.equals(voyage)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ajoute un trajet aux favoris (sans doublon) et sauvegarde immédiatement
     * sur disque.
     *
     * @param data le trajet à ajouter
     */
    public void ajouterFavori(TrajetData data) {
        if (data == null || estFavori(data.voyage))
            return;
        favoris.add(0, data);
        synchroniserFavori(data.voyage, true);
        sauvegarderFavoris();
    }

    /**
     * Retire un trajet des favoris et sauvegarde.
     *
     * @param data le trajet à retirer
     */
    public void retirerFavori(TrajetData data) {
        if (data == null)
            return;
        favoris.removeIf(td -> td.voyage.equals(data.voyage));
        synchroniserFavori(data.voyage, false);
        sauvegarderFavoris();
    }

    /**
     * Met à jour l'état favori de toutes les instances (favoris et historique)
     * qui correspondent au même voyage, afin que les vues restent cohérentes.
     *
     * @param voyage le voyage concerné
     * @param favori la nouvelle valeur du drapeau favori
     */
    private void synchroniserFavori(Voyage voyage, boolean favori) {
        for (TrajetData td : favoris) {
            if (td.voyage.equals(voyage)) {
                td.favori = favori;
            }
        }
        for (TrajetData td : historique) {
            if (td.voyage.equals(voyage)) {
                td.favori = favori;
            }
        }
    }

    /**
     * Ajoute un trajet à l'historique (sans doublon), le marque comme validé
     * et sauvegarde.
     *
     * @param data le trajet à ajouter
     */
    public void ajouterHistorique(TrajetData data) {
        if (data == null)
            return;
        boolean existe = false;
        for (TrajetData td : historique) {
            if (td.voyage.equals(data.voyage)) {
                existe = true;
                break;
            }
        }
        if (existe)
            return;
        data.valide = true;
        historique.add(0, data);
        sauvegarderHistorique();
    }

    private void sauvegarderFavoris() {
        try {
            TrajetStorage.sauvegarder(FICHIER_FAVORIS, voyagesDe(favoris));
        } catch (IOException e) {
            System.err.println("Erreur de sauvegarde des favoris : " + e.getMessage());
        }
    }

    private void sauvegarderHistorique() {
        try {
            TrajetStorage.sauvegarder(FICHIER_HISTORIQUE, voyagesDe(historique));
        } catch (IOException e) {
            System.err.println("Erreur de sauvegarde de l'historique : " + e.getMessage());
        }
    }

    private List<Voyage> voyagesDe(List<TrajetData> trajets) {
        List<Voyage> voyages = new ArrayList<>();
        for (TrajetData td : trajets) {
            voyages.add(td.voyage);
        }
        return voyages;
    }

    /**
     * Recharge les favoris et l'historique depuis le disque et reconstruit
     * les {@link TrajetData} associés.
     */
    private void chargerDonnees() {
        try {
            List<Voyage> favVoyages = TrajetStorage.charger(FICHIER_FAVORIS);
            double minCo2Fav = minCo2(favVoyages);
            for (Voyage v : favVoyages) {
                TrajetData td = trajetFactory.build(v, minCo2Fav);
                td.favori = true;
                favoris.add(td);
            }
        } catch (IOException e) {
            System.err.println("Erreur de chargement des favoris : " + e.getMessage());
        }

        try {
            List<Voyage> histoVoyages = TrajetStorage.charger(FICHIER_HISTORIQUE);
            double minCo2Histo = minCo2(histoVoyages);
            for (Voyage v : histoVoyages) {
                TrajetData td = trajetFactory.build(v, minCo2Histo);
                td.valide = true;
                td.favori = estFavori(v);
                historique.add(td);
            }
        } catch (IOException e) {
            System.err.println("Erreur de chargement de l'historique : " + e.getMessage());
        }
    }

    /**
     * Renvoie le plus petit CO2 d'une liste de voyages, utilisé pour repérer
     * le trajet le plus écologique.
     *
     * @param voyages la liste à examiner
     * @return le minimum, ou {@link Double#MAX_VALUE} si la liste est vide
     */
    private double minCo2(List<Voyage> voyages) {
        double min = Double.MAX_VALUE;
        for (Voyage v : voyages) {
            if (!v.getAretes().isEmpty()) {
                min = Math.min(min, v.coutTotal(TypeCout.CO2));
            }
        }
        return min;
    }
}
