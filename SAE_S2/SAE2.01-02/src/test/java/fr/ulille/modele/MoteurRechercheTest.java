package fr.ulille.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.exception.VilleInexistanteException;

/**
 * Tests du moteur de recherche de voyages ({@link MoteurRecherche}).
 * Les donnees sont chargees depuis les fichiers CSV du reseau ; les tests
 * supposent un repertoire courant a la racine du projet.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class MoteurRechercheTest {

    private MoteurRecherche moteur;

    @BeforeEach
    void initTest() throws IOException, DonneeInvalideException {
        moteur = new MoteurRecherche();
    }

    @Test
    @DisplayName("Le moteur se construit a partir des fichiers de donnees")
    void shouldBuildEngine() {
        assertNotNull(moteur);
    }

    @Test
    @DisplayName("rechercher renvoie au moins un voyage entre deux villes existantes")
    void shouldFindVoyageBetweenExistingCities() throws VilleInexistanteException {
        List<Voyage> voyages = moteur.rechercher(
                "Lille", "Paris",
                0.2, 0.3, 0.5,
                0, 100000, 0, 100000, 0, 100000);

        assertFalse(voyages.isEmpty());
    }

    @Test
    @DisplayName("rechercher leve VilleInexistanteException pour une ville absente")
    void shouldThrowForUnknownCity() {
        assertThrows(VilleInexistanteException.class, () -> moteur.rechercher(
                "VilleQuiNexistePas", "Paris",
                0.2, 0.3, 0.5,
                0, 100000, 0, 100000, 0, 100000));
    }
}
