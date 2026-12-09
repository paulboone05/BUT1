package fr.ulille.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Tests de la persistance des voyages par serialisation ({@link TrajetStorage}).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class TrajetStorageTest {

    private Voyage construireVoyage() {
        Voyage v = new Voyage();
        v.ajouterArete(
                new Arete(new Ville("Lille"), new Ville("Paris"), ModaliteTransport.TRAIN, 60, 1.5, 50));
        return v;
    }

    @Test
    @DisplayName("charger renvoie une liste vide si le fichier n'existe pas")
    void shouldReturnEmptyWhenFileMissing(@TempDir Path dossier) throws IOException {
        Path fichier = dossier.resolve("inexistant.ser");

        List<Voyage> voyages = TrajetStorage.charger(fichier);

        assertTrue(voyages.isEmpty());
    }

    @Test
    @DisplayName("sauvegarder puis charger restitue le meme nombre de voyages")
    void shouldRoundTripSize(@TempDir Path dossier) throws IOException {
        Path fichier = dossier.resolve("voyages.ser");
        List<Voyage> aSauver = new ArrayList<>();
        aSauver.add(construireVoyage());

        TrajetStorage.sauvegarder(fichier, aSauver);
        List<Voyage> charges = TrajetStorage.charger(fichier);

        assertEquals(1, charges.size());
    }

    @Test
    @DisplayName("sauvegarder puis charger restitue un voyage egal a l'original")
    void shouldRoundTripContent(@TempDir Path dossier) throws IOException {
        Path fichier = dossier.resolve("voyages.ser");
        Voyage original = construireVoyage();
        List<Voyage> aSauver = new ArrayList<>();
        aSauver.add(original);

        TrajetStorage.sauvegarder(fichier, aSauver);
        List<Voyage> charges = TrajetStorage.charger(fichier);

        assertEquals(original, charges.get(0));
    }

    @Test
    @DisplayName("sauvegarder cree le dossier parent au besoin")
    void shouldCreateParentDirectory(@TempDir Path dossier) throws IOException {
        Path fichier = dossier.resolve("sous-dossier").resolve("voyages.ser");
        List<Voyage> aSauver = new ArrayList<>();
        aSauver.add(construireVoyage());

        TrajetStorage.sauvegarder(fichier, aSauver);

        assertTrue(fichier.toFile().exists());
    }

    @Test
    @DisplayName("sauvegarder une liste vide puis charger renvoie une liste vide")
    void shouldRoundTripEmptyList(@TempDir Path dossier) throws IOException {
        Path fichier = dossier.resolve("vide.ser");

        TrajetStorage.sauvegarder(fichier, new ArrayList<>());
        List<Voyage> charges = TrajetStorage.charger(fichier);

        assertTrue(charges.isEmpty());
    }
}
