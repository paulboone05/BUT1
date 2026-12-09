package fr.ulille.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import fr.ulille.modele.VilleMap;

/**
 * Parseur du fichier CSV des coordonnees geographiques des villes
 * (nom, latitude, longitude) utilise pour positionner les villes sur la carte.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class VilleMapParser {

    /** Villes indexées par nom. */
    private final Map<String, VilleMap> cities = new HashMap<>();

    /**
     * Construit le parseur et charge immédiatement le fichier indiqué.
     *
     * @param filePath chemin de la ressource CSV à charger
     */
    public VilleMapParser(String filePath) {
        load(filePath);
    }

    private void load(String filePath) {

        try (
                InputStream is = getClass().getResourceAsStream(filePath);
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(is, StandardCharsets.UTF_8))) {

            if (is == null) {
                throw new RuntimeException("Fichier CSV introuvable : " + filePath);
            }

            String line;
            while ((line = br.readLine()) != null) {

                String[] parts = line.split(",");

                if (parts.length != 3) {
                    System.err.println("Ligne CSV invalide : " + line);
                    continue;
                }

                try {
                    String name = parts[0].trim();
                    double lat = Double.parseDouble(parts[1].trim());
                    double lon = Double.parseDouble(parts[2].trim());

                    cities.put(name, new VilleMap(name, lat, lon));

                } catch (NumberFormatException e) {
                    System.err.println("Coordonnées invalides pour : " + parts[0]);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Erreur lecture fichier CSV", e);
        }
    }

    /**
     * Renvoie la ville géolocalisée correspondant au nom donné.
     *
     * @param name le nom de la ville
     * @return la {@link VilleMap} associée, ou {@code null} si absente
     */
    public VilleMap getCity(String name) {
        return cities.get(name);
    }

    /**
     * Renvoie toutes les villes géolocalisées chargées.
     *
     * @return toutes les villes géolocalisées chargées
     */
    public Collection<VilleMap> getAll() {
        return cities.values();
    }
}