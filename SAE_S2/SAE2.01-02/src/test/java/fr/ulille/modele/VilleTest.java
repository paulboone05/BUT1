package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import fr.ulille.but.sae_s2_2026.Lieu;

class VilleTest {

    private Ville v1;

    @BeforeEach
    void initTest() {
        v1 = new Ville("Lille");
    }

    @Test
    @DisplayName("La ville n'est pas null apres creation")
    void shouldNotBeNull() {
        assertNotNull(v1);
    }

    @Test
    @DisplayName("getName renvoie le nom donne")
    void shouldGetName() {
        assertEquals("Lille", v1.getName());
    }

    @Test
    @DisplayName("setName change bien le nom")
    void shouldSetName() {
        v1.setName("Paris");
        assertEquals("Paris", v1.getName());
    }

    @Test
    @DisplayName("toString renvoie le nom entre parentheses")
    void shouldToStringWork() {
        assertEquals("(Lille)", v1.toString());
    }

    @Test
    @DisplayName("Une ville est une instance de Lieu")
    void shouldBeInstanceOfLieu() {
        assertTrue(v1 instanceof Lieu);
    }

    @Test
    @DisplayName("Deux villes avec le meme nom sont egales")
    void shouldBeEqualWhenSameName() {
        Ville v2 = new Ville("Lille");
        assertEquals(v1, v2);
    }

    @Test
    @DisplayName("Deux villes avec des noms differents ne sont pas egales")
    void shouldNotBeEqualWhenDifferentName() {
        Ville v2 = new Ville("Paris");
        assertNotEquals(v1, v2);
    }

    @Test
    @DisplayName("Une ville n'est pas egale a null")
    void shouldNotBeEqualToNull() {
        assertNotEquals(v1, null);
    }

    @Test
    @DisplayName("Une ville est egale a elle-meme")
    void shouldBeEqualToItself() {
        assertEquals(v1, v1);
    }
}