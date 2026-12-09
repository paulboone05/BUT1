package fr.ulille.util;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Lecteur de fichiers CSV.
 * Lit un fichier CSV et retourne son contenu sous forme de tableau de String.
 *
 * @author Mathias Thiebaut
 * @version 2.0
 * @since 2026/05/29
 */
public class CSVReader {

    /** Classe utilitaire : pas d'instanciation. */
    private CSVReader() {
    }

    /**
     * Lit un fichier CSV et retourne chaque ligne dans un tableau de String.
     *
     * @param path le chemin vers le fichier CSV a lire
     * @return un tableau de String contenant chaque ligne du fichier
     * @throws FileNotFoundException si le fichier n'existe pas
     * @throws IOException           si une erreur de lecture survient
     */
    public static String[] read(String path) throws IOException {

        var stream = CSVReader.class.getResourceAsStream(path);

        if (stream == null) {
            throw new FileNotFoundException(
                    "Ressource introuvable : " + path);
        }

        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        }

        return lines.toArray(new String[0]);
    }
}