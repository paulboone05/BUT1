package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import fr.ulille.but.sae_s2_2026.Connexion;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

class AreteTest {

    private Ville lille;
    private Ville paris;
    private Arete a1;

    @BeforeEach
    void initTest() {
        lille = new Ville("Lille");
        paris = new Ville("Paris");
        a1 = new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50);
    }

    @Test
    @DisplayName("L'arete n'est pas null apres creation")
    void shouldNotBeNull() {
        assertNotNull(a1);
    }

    @Test
    @DisplayName("Une arete est une instance de Connexion")
    void shouldBeInstanceOfConnexion() {
        assertTrue(a1 instanceof Connexion);
    }

    @Test
    @DisplayName("getDepart renvoie le lieu de depart")
    void shouldGetDepart() {
        assertEquals(lille, a1.getDepart());
    }

    @Test
    @DisplayName("setDepart change le lieu de depart")
    void shouldSetDepart() {
        Ville lyon = new Ville("Lyon");
        a1.setDepart(lyon);
        assertEquals(lyon, a1.getDepart());
    }

    @Test
    @DisplayName("getArrivee renvoie le lieu d'arrivee")
    void shouldGetArrivee() {
        assertEquals(paris, a1.getArrivee());
    }

    @Test
    @DisplayName("setArrivee change le lieu d'arrivee")
    void shouldSetArrivee() {
        Ville lyon = new Ville("Lyon");
        a1.setArrivee(lyon);
        assertEquals(lyon, a1.getArrivee());
    }

    @Test
    @DisplayName("getModalite renvoie la modalite de transport")
    void shouldGetModalite() {
        assertEquals(ModaliteTransport.TRAIN, a1.getModalite());
    }

    @Test
    @DisplayName("setTransport change la modalite")
    void shouldSetTransport() {
        a1.setTransport(ModaliteTransport.AVION);
        assertEquals(ModaliteTransport.AVION, a1.getModalite());
    }

    @Test
    @DisplayName("getDuree renvoie la duree")
    void shouldGetDuree() {
        assertEquals(60, a1.getDuree());
    }

    @Test
    @DisplayName("setDuree change la duree")
    void shouldSetDuree() {
        a1.setDuree(120);
        assertEquals(120, a1.getDuree());
    }

    @Test
    @DisplayName("getCo2 renvoie les emissions CO2")
    void shouldGetCo2() {
        assertEquals(1.5, a1.getCo2());
    }

    @Test
    @DisplayName("setCo2 change les emissions CO2")
    void shouldSetCo2() {
        a1.setCo2(3.0);
        assertEquals(3.0, a1.getCo2());
    }

    @Test
    @DisplayName("getPrice renvoie le prix")
    void shouldGetPrice() {
        assertEquals(50, a1.getPrice());
    }

    @Test
    @DisplayName("setPrice change le prix")
    void shouldSetPrice() {
        a1.setPrice(100);
        assertEquals(100, a1.getPrice());
    }

    @Test
    @DisplayName("toString affiche le depart, arrivee et modalite")
    void shouldToStringWork() {
        assertEquals("[(Lille) --> (Paris) {TRAIN}]", a1.toString());
    }

    @Test
    @DisplayName("Le constructeur a deux arguments laisse les autres champs a zero/null")
    void shouldBuildWithTwoArguments() {
        Arete a2 = new Arete(lille, paris);
        assertEquals(0, a2.getDuree());
    }

    @Test
    @DisplayName("Le constructeur a deux arguments met la modalite a null")
    void shouldBuildWithTwoArgumentsNullModalite() {
        Arete a2 = new Arete(lille, paris);
        assertNull(a2.getModalite());
    }

    @Test
    @DisplayName("Deux aretes avec les memes attributs sont egales")
    void shouldBeEqualWhenSameAttributes() {
        Arete a2 = new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50);
        assertEquals(a1, a2);
    }

    @Test
    @DisplayName("Deux aretes avec une modalite differente ne sont pas egales")
    void shouldNotBeEqualWhenDifferentModalite() {
        Arete a2 = new Arete(lille, paris, ModaliteTransport.AVION, 60, 1.5, 50);
        assertNotEquals(a1, a2);
    }

    @Test
    @DisplayName("Une arete n'est pas egale a null")
    void shouldNotBeEqualToNull() {
        assertNotEquals(a1, null);
    }

    @Test
    @DisplayName("Une arete est egale a elle-meme")
    void shouldBeEqualToItself() {
        assertEquals(a1, a1);
    }

    @Test
    @DisplayName("Une arete n'est pas egale a un objet d'un autre type")
    void shouldNotBeEqualToOtherType() {
        assertNotEquals(a1, "une chaine");
    }

    @Test
    @DisplayName("Deux aretes egales ont le meme hashCode")
    void shouldHaveSameHashCodeWhenEqual() {
        Arete a2 = new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50);
        assertEquals(a1.hashCode(), a2.hashCode());
    }
}