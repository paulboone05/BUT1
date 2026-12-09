package fr.ulille.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests du POJO {@link VilleMap} (nom + coordonnees geographiques).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class VilleMapTest {

    private VilleMap lille;

    @BeforeEach
    void initTest() {
        lille = new VilleMap("Lille", 50.6292, 3.0573);
    }

    @Test
    @DisplayName("La ville n'est pas null apres creation")
    void shouldNotBeNull() {
        assertNotNull(lille);
    }

    @Test
    @DisplayName("getName renvoie le nom donne")
    void shouldGetName() {
        assertEquals("Lille", lille.getName());
    }

    @Test
    @DisplayName("getLat renvoie la latitude donnee")
    void shouldGetLat() {
        assertEquals(50.6292, lille.getLat());
    }

    @Test
    @DisplayName("getLon renvoie la longitude donnee")
    void shouldGetLon() {
        assertEquals(3.0573, lille.getLon());
    }
}
