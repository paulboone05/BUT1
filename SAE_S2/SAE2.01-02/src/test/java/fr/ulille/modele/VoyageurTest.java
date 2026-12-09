package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class VoyageurTest {

    private Voyageur v1;

    @BeforeEach
    void initTest() {
        v1 = new Voyageur("Mathias", 0.2, 0.3,0.5);
    }

    @Test
    @DisplayName("Le voyageur n'est pas null apres creation")
    void shouldNotBeNull() {
        assertNotNull(v1);
    }

    @Test
    @DisplayName("getNom renvoie le nom donne")
    void shouldGetNom() {
        assertEquals("Mathias", v1.getNom());
    }


    @Test
    @DisplayName("setNom change bien le nom")
    void shouldSetNom() {
        v1.setNom("Paul");
        assertEquals("Paul", v1.getNom());
    }


    @Test
    @DisplayName("toString renvoie la bonne chaine")
    void shouldToStringWork() {
        assertEquals("Voyageur[Mathias]", v1.toString());
    }

    @Test
    @DisplayName("Deux voyageurs avec memes attributs sont egaux")
    void shouldBeEqualWhenSameAttributes() {
        Voyageur v2 = new Voyageur("Mathias", 0.2, 0.3, 0.5);
        assertEquals(v1, v2);
    }

    @Test
    @DisplayName("Deux voyageurs avec noms differents ne sont pas egaux")
    void shouldNotBeEqualWhenDifferentNom() {
        Voyageur v2 = new Voyageur("Paul", 0.2, 0.3,0.5);
        assertNotEquals(v1, v2);
    }

    @Test
    @DisplayName("Deux voyageurs avec criteres differents ne sont pas egaux")
    void shouldNotBeEqualWhenDifferentCritere() {
        Voyageur v2 = new Voyageur("Mathias", 0.2, 0.5, 0.3);
        assertNotEquals(v1, v2);
    }

    @Test
    @DisplayName("Un voyageur n'est pas egal a null")
    void shouldNotBeEqualToNull() {
        assertNotEquals(v1, null);
    }

    @Test
    @DisplayName("Un voyageur est egal a lui-meme")
    void shouldBeEqualToItself() {
        assertEquals(v1, v1);
    }

    @Test
    @DisplayName("Un voyageur n'est pas egal a un objet d'un autre type")
    void shouldNotBeEqualToOtherType() {
        assertNotEquals(v1, "une chaine");
    }

    @Test
    @DisplayName("getPoidsTemps renvoie le poids du temps")
    void shouldGetPoidsTemps() {
        assertEquals(0.2, v1.getPoidsTemps());
    }

    @Test
    @DisplayName("getPoidsCo2 renvoie le poids du CO2")
    void shouldGetPoidsCo2() {
        assertEquals(0.3, v1.getPoidsCo2());
    }

    @Test
    @DisplayName("getPoidsPrix renvoie le poids du prix")
    void shouldGetPoidsPrix() {
        assertEquals(0.5, v1.getPoidsPrix());
    }

    @Test
    @DisplayName("setPoidsTemps change le poids du temps")
    void shouldSetPoidsTemps() {
        v1.setPoidsTemps(0.4);
        assertEquals(0.4, v1.getPoidsTemps());
    }

    @Test
    @DisplayName("setPoidsCo2 change le poids du CO2")
    void shouldSetPoidsCo2() {
        v1.setPoidsCo2(0.6);
        assertEquals(0.6, v1.getPoidsCo2());
    }

    @Test
    @DisplayName("setPoidsPrix change le poids du prix")
    void shouldSetPoidsPrix() {
        v1.setPoidsPrix(0.1);
        assertEquals(0.1, v1.getPoidsPrix());
    }

    @Test
    @DisplayName("Le constructeur leve une exception si les poids ne somment pas a 1.0")
    void shouldThrowWhenWeightsDoNotSumToOne() {
        assertThrows(IllegalArgumentException.class,
                () -> new Voyageur("Paul", 0.5, 0.5, 0.5));
    }

    @Test
    @DisplayName("Deux voyageurs egaux ont le meme hashCode")
    void shouldHaveSameHashCodeWhenEqual() {
        Voyageur v2 = new Voyageur("Mathias", 0.2, 0.3, 0.5);
        assertEquals(v1.hashCode(), v2.hashCode());
    }
}