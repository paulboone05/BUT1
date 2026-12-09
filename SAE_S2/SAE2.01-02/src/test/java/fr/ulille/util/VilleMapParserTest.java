package fr.ulille.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.modele.VilleMap;

/**
 * Tests du parseur de coordonnees geographiques ({@link VilleMapParser}).
 * Le parseur lit une ressource du classpath ({@code /fr/ulille/data/coordonees.csv}).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class VilleMapParserTest {

    private static final String RESSOURCE = "/fr/ulille/data/coordonees.csv";

    private VilleMapParser parser;

    @BeforeEach
    void initTest() {
        parser = new VilleMapParser(RESSOURCE);
    }

    @Test
    @DisplayName("getCity renvoie la ville lue dans la ressource")
    void shouldParseValidCity() {
        VilleMap paris = parser.getCity("Paris");
        assertEquals("Paris", paris.getName());
    }

    @Test
    @DisplayName("getCity renvoie la bonne latitude")
    void shouldParseLatitude() {
        VilleMap paris = parser.getCity("Paris");
        assertEquals(48.8566, paris.getLat());
    }

    @Test
    @DisplayName("getAll renvoie les villes lues dans la ressource")
    void shouldParseAllCities() {
        assertFalse(parser.getAll().isEmpty());
    }

    @Test
    @DisplayName("getCity renvoie null pour une ville absente")
    void shouldReturnNullForUnknownCity() {
        assertNull(parser.getCity("VilleQuiNexistePas"));
    }

    @Test
    @DisplayName("une ressource inexistante provoque une RuntimeException")
    void shouldThrowWhenResourceMissing() {
        assertThrows(RuntimeException.class,
                () -> new VilleMapParser("/fr/ulille/data/inexistant.csv"));
    }

    @Test
    @DisplayName("les lignes mal formees (mauvais nombre de champs ou coordonnees invalides) sont ignorees")
    void shouldSkipMalformedLines() {
        VilleMapParser parserTest = new VilleMapParser("/fr/ulille/data/villes-test.csv");
        // Sur 4 lignes : 2 valides (Paris, Lille), 1 avec 2 champs, 1 avec coords non numeriques.
        assertEquals(2, parserTest.getAll().size());
    }
}
