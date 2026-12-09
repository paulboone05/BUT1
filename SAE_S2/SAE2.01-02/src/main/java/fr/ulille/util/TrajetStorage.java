package fr.ulille.util;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import fr.ulille.modele.Voyage;

/**
 * Sauvegarde et chargement de voyages sur le disque (favoris, historique).
 * 
 * @author Mathias Thiebaut
 * @version 2.0
 */
public final class TrajetStorage {

    private TrajetStorage() {
    }

    /**
     * Serialise la liste de voyages dans le fichier indique (flux d'octets).
     * Le dossier parent est cree au besoin.
     *
     * @param path    le fichier de destination
     * @param voyages les voyages a sauvegarder
     * @throws IOException si l'ecriture echoue
     */
    public static void sauvegarder(Path path, List<Voyage> voyages) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(path.toFile()))) {
            oos.writeObject(new ArrayList<>(voyages));
        }
    }

    /**
     * Deserialise les voyages contenus dans le fichier indique.
     *
     * @param path le fichier a lire
     * @return la liste des voyages (vide si le fichier n'existe pas)
     * @throws IOException si la lecture ou la deserialisation echoue
     */
    @SuppressWarnings("unchecked")
    public static List<Voyage> charger(Path path) throws IOException {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(path.toFile()))) {
            Object lu = ois.readObject();
            if (lu instanceof List<?>) {
                return (List<Voyage>) lu;
            }
            return new ArrayList<>();
        } catch (ClassNotFoundException e) {
            throw new IOException("Classe introuvable lors de la deserialisation", e);
        }
    }
}
