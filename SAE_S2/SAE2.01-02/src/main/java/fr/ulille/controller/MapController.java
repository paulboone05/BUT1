package fr.ulille.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.paint.Color;

import com.sothawo.mapjfx.Coordinate;
import com.sothawo.mapjfx.CoordinateLine;
import com.sothawo.mapjfx.Extent;
import com.sothawo.mapjfx.MapView;
import com.sothawo.mapjfx.Marker;

import fr.ulille.modele.Arete;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

/**
 * Controleur de la carte : gere l'affichage et la comparaison de plusieurs
 * voyages sur la {@link MapView} (traces, marqueurs et couleurs distinctes).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class MapController {

    /**
     * Palette de couleurs distinctes pour comparer plusieurs trajets sur la carte.
     */
    private static final Color[] PALETTE = {
            Color.web("#1976D2"), Color.web("#E53935"), Color.web("#43A047"),
            Color.web("#FB8C00"), Color.web("#8E24AA"), Color.web("#00ACC1"),
            Color.web("#F4511E"), Color.web("#3949AB")
    };

    private final MapView mapView;
    private final Map<String, Coordinate> villes;

    // Éléments graphiques associés à chaque voyage actuellement affiché.
    private final Map<Voyage, List<CoordinateLine>> trajetLines = new LinkedHashMap<>();
    private final Map<Voyage, List<Marker>> trajetMarkers = new LinkedHashMap<>();
    private final Map<Voyage, List<Coordinate>> trajetPoints = new LinkedHashMap<>();
    private int colorIndex = 0;

    /**
     * Construit le contrôleur de carte.
     *
     * @param mapView la vue carte à piloter
     * @param villes  table des coordonnées par nom de ville
     */
    public MapController(MapView mapView, Map<String, Coordinate> villes) {
        this.mapView = mapView;
        this.villes = villes;
    }

    /**
     * Efface proprement tous les tracés et marqueurs actuellement visibles sur la
     * carte.
     */
    public void clearTrajet() {
        for (List<CoordinateLine> lines : trajetLines.values()) {
            for (CoordinateLine line : lines) {
                mapView.removeCoordinateLine(line);
            }
        }
        for (List<Marker> markers : trajetMarkers.values()) {
            for (Marker marker : markers) {
                mapView.removeMarker(marker);
            }
        }
        trajetLines.clear();
        trajetMarkers.clear();
        trajetPoints.clear();
        colorIndex = 0;
    }

    /**
     * Affiche un voyage seul sur la carte (efface les autres au préalable).
     * Les lignes sont colorées selon la modalité de transport.
     *
     * @param voyage le voyage à afficher
     */
    public void afficherTrajet(Voyage voyage) {
        clearTrajet();
        if (voyage == null) {
            return;
        }
        dessinerTrajet(voyage, null);
        ajusterVue();
    }

    /**
     * Ajoute un voyage sur la carte sans effacer les autres, pour pouvoir
     * comparer plusieurs trajets en même temps. Chaque trajet reçoit une
     * couleur distincte issue de la palette.
     *
     * @param voyage le voyage à ajouter
     */
    public void ajouterTrajet(Voyage voyage) {
        if (voyage == null || trajetLines.containsKey(voyage)) {
            return;
        }
        Color color = PALETTE[colorIndex % PALETTE.length];
        colorIndex++;
        dessinerTrajet(voyage, color);
        ajusterVue();
    }

    /**
     * Retire un voyage précédemment ajouté à la carte et réajuste la vue
     * sur les trajets restants.
     *
     * @param voyage le voyage à retirer
     */
    public void retirerTrajet(Voyage voyage) {
        List<CoordinateLine> lines = trajetLines.remove(voyage);
        if (lines != null) {
            for (CoordinateLine line : lines) {
                mapView.removeCoordinateLine(line);
            }
        }
        List<Marker> markers = trajetMarkers.remove(voyage);
        if (markers != null) {
            for (Marker marker : markers) {
                mapView.removeMarker(marker);
            }
        }
        trajetPoints.remove(voyage);
        ajusterVue();
    }

    /**
     * Indique si un voyage est actuellement affiché sur la carte.
     *
     * @param voyage le voyage testé
     * @return {@code true} si le voyage est affiché
     */
    public boolean estAffiche(Voyage voyage) {
        return trajetLines.containsKey(voyage);
    }

    /**
     * Trace les lignes et marqueurs d'un voyage et mémorise les éléments créés.
     *
     * @param voyage      le voyage à dessiner
     * @param forcedColor couleur unique pour toutes les lignes (comparaison),
     *                    ou {@code null} pour colorer selon la modalité
     */
    private void dessinerTrajet(Voyage voyage, Color forcedColor) {
        if (voyage.getAretes() == null || voyage.getAretes().isEmpty()) {
            return;
        }

        List<Arete> aretes = voyage.getAretes();
        List<CoordinateLine> lines = new ArrayList<>();
        List<Marker> markers = new ArrayList<>();
        List<Coordinate> points = new ArrayList<>();

        for (Arete a : aretes) {
            if (a.getDepart() == null || a.getArrivee() == null)
                continue;

            String villeDep = ((Ville) a.getDepart()).getName().split("-")[0].trim();
            String villeArr = ((Ville) a.getArrivee()).getName().split("-")[0].trim();

            Coordinate c1 = villes.get(villeDep);
            Coordinate c2 = villes.get(villeArr);

            if (c1 == null || c2 == null || c1.equals(c2)) {
                continue;
            }

            if (!points.contains(c1))
                points.add(c1);
            if (!points.contains(c2))
                points.add(c2);

            CoordinateLine line = new CoordinateLine(c1, c2);
            line.setColor(forcedColor != null ? forcedColor : getColorForMode(a.getModalite()));
            line.setWidth(6);
            line.setVisible(true);

            mapView.addCoordinateLine(line);
            lines.add(line);
        }

        String premierDep = ((Ville) aretes.get(0).getDepart()).getName().split("-")[0].trim();
        String dernierArr = ((Ville) aretes.get(aretes.size() - 1).getArrivee()).getName().split("-")[0].trim();

        Coordinate coordPremierDep = villes.get(premierDep);
        Coordinate coordDernierArr = villes.get(dernierArr);

        for (int i = 0; i < aretes.size(); i++) {
            Arete current = aretes.get(i);
            String vDep = ((Ville) current.getDepart()).getName().split("-")[0].trim();
            Coordinate cDep = villes.get(vDep);

            if (cDep != null) {
                Marker.Provided style;
                if (cDep.equals(coordPremierDep)) {
                    style = Marker.Provided.RED;
                } else if (i > 0 && aretes.get(i - 1).getModalite() != current.getModalite()) {
                    style = Marker.Provided.RED;
                } else {
                    style = Marker.Provided.BLUE;
                }
                ajouterMarqueurSiAbsent(cDep, style, markers);
            }

            if (i == aretes.size() - 1 && coordDernierArr != null) {
                ajouterMarqueurSiAbsent(coordDernierArr, Marker.Provided.RED, markers);
            }
        }

        trajetLines.put(voyage, lines);
        trajetMarkers.put(voyage, markers);
        trajetPoints.put(voyage, points);
    }

    /**
     * Réajuste la vue de la carte pour englober tous les trajets affichés.
     */
    private void ajusterVue() {
        List<Coordinate> tousLesPoints = new ArrayList<>();
        for (List<Coordinate> pts : trajetPoints.values()) {
            tousLesPoints.addAll(pts);
        }
        if (tousLesPoints.isEmpty()) {
            return;
        }

        Extent zoneReelle = Extent.forCoordinates(tousLesPoints);
        Coordinate minCoord = zoneReelle.getMin();
        Coordinate maxCoord = zoneReelle.getMax();

        double marge = 0.5;
        Coordinate minElargi = new Coordinate(minCoord.getLatitude() - marge, minCoord.getLongitude() - marge);
        Coordinate maxElargi = new Coordinate(maxCoord.getLatitude() + marge, maxCoord.getLongitude() + marge);

        final Extent zoneAeree = Extent.forCoordinates(List.of(minElargi, maxElargi));

        javafx.application.Platform.runLater(() -> mapView.setExtent(zoneAeree));
    }

    /**
     * Instancie et affiche un marqueur natif sothawo s'il n'existe pas déjà à cette
     * coordonnée pour le trajet courant.
     */
    private void ajouterMarqueurSiAbsent(Coordinate coord, Marker.Provided styleParDefaut, List<Marker> into) {
        for (Marker existing : into) {
            if (existing.getPosition() != null && existing.getPosition().equals(coord)) {
                return;
            }
        }

        Marker marker = Marker.createProvided(styleParDefaut);
        marker.setPosition(coord);
        marker.setVisible(true);

        mapView.addMarker(marker);
        into.add(marker);
    }

    /**
     * Associe une couleur JavaFX spécifique à chaque ModaliteTransport.
     */
    private Color getColorForMode(ModaliteTransport mode) {
        if (mode == null)
            return Color.GRAY;
        return switch (mode) {
            case TRAIN -> Color.web("#8BC34A");
            case BUS -> Color.web("#42A5F5");
            case AVION -> Color.web("#EF5350");
        };
    }
}