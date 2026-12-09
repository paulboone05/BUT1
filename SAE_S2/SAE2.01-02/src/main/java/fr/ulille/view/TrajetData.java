package fr.ulille.view;

import fr.ulille.modele.Voyage;
import javafx.scene.image.Image;

/**
 * Données préformatées pour l'affichage d'une carte de trajet (modèle de la
 * couche vue).
 *
 * @author Mathias Thiebaut
 * @version 1.0
 */
public class TrajetData {
    /** Icône du mode principal (première arête). */
    final Image mainMode;
    /** Prix total formaté. */
    final String prix;
    /** Indicateur visuel optionnel. */
    final Image triangle;
    /** CO2 total formaté. */
    final String co2;
    /** Durée totale formatée. */
    final String duree;
    /** Villes traversées dans l'ordre (départ et arrivée inclus). */
    final String[] villes;
    /** Icônes de mode entre chaque paire de villes consécutives. */
    final Image[] modes;
    /** True si ce trajet est le moins polluant de la liste affichée. */
    final boolean eco;
    /** Voyage métier sous-jacent. */
    final Voyage voyage;
    /** True si le trajet est en favori. */
    boolean favori;
    /** True si le trajet a été validé (présent dans l'historique). */
    boolean valide;

    /**
     * Construit les données d'affichage d'un trajet.
     *
     * @param mainMode icône du mode principal
     * @param prix     prix total formaté
     * @param triangle indicateur visuel (peut être null)
     * @param co2      CO2 total formaté
     * @param duree    durée totale formatée
     * @param villes   villes traversées
     * @param modes    icônes de mode entre chaque paire de villes
     * @param eco      true si trajet le moins polluant
     * @param voyage   voyage métier
     */
    public TrajetData(Image mainMode, String prix, Image triangle, String co2, String duree,
            String[] villes, Image[] modes, boolean eco, Voyage voyage) {
        this.mainMode = mainMode;
        this.prix = prix;
        this.triangle = triangle;
        this.co2 = co2;
        this.duree = duree;
        this.villes = villes;
        this.modes = modes;
        this.eco = eco;
        this.voyage = voyage;
    }
}
