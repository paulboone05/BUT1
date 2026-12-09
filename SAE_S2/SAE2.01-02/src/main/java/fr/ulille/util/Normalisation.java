package fr.ulille.util;

import java.text.Normalizer;

/**
 * Utilitaire de normalisation de texte pour faire le pont entre l'IHM
 * (qui peut afficher des accents, ex. "Saint-Étienne") et les données du
 * programme qui sont sans accent (ex. "Saint-Etienne" dans reseau.csv).
 *
 * @author Mathias Thiebaut
 * @version 1.0
 */
public final class Normalisation {

    private Normalisation() {
    }

    /**
     * Supprime les accents d'une chaine : é/è/ê -> e, É -> E, à -> a, etc.
     *
     * @param s la chaine a normaliser (peut etre null)
     * @return la chaine sans accent, ou null si l'entree est null
     */
    public static String sansAccent(String s) {
        if (s == null) {
            return null;
        }
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
