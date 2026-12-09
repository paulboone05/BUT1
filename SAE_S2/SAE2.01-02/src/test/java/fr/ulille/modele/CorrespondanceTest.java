package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;

class CorrespondanceTest {

    private Correspondance corr;
    private Ville lille;

    @BeforeEach
    void initTest() {
        lille = new Ville("Lille");
        corr = new Correspondance(lille, ModaliteTransport.TRAIN, ModaliteTransport.BUS, 15, 0.2, 0);
    }

    @Test
    @DisplayName("getVille renvoie la bonne ville")
    void shouldGetVille() {
        assertEquals(lille, corr.getVille());
    }

    @Test
    @DisplayName("getModaliteArrivee renvoie la bonne modalite")
    void shouldGetModaliteArrivee() {
        assertEquals(ModaliteTransport.TRAIN, corr.getModaliteArrivee());
    }

    @Test
    @DisplayName("getModaliteDepart renvoie la bonne modalite")
    void shouldGetModaliteDepart() {
        assertEquals(ModaliteTransport.BUS, corr.getModaliteDepart());
    }

    @Test
    @DisplayName("getDuree renvoie la bonne duree")
    void shouldGetDuree() {
        assertEquals(15, corr.getDuree());
    }

    @Test
    @DisplayName("getCo2 renvoie la bonne valeur")
    void shouldGetCo2() {
        assertEquals(0.2, corr.getCo2());
    }

    @Test
    @DisplayName("getPrix renvoie le bon prix")
    void shouldGetPrix() {
        assertEquals(0, corr.getPrix());
    }

    @Test
    @DisplayName("getCout TEMPS renvoie la duree")
    void shouldGetCoutTemps() {
        assertEquals(15.0, corr.getCout(TypeCout.TEMPS));
    }

    @Test
    @DisplayName("getCout CO2 renvoie les emissions")
    void shouldGetCoutCo2() {
        assertEquals(0.2, corr.getCout(TypeCout.CO2));
    }

    @Test
    @DisplayName("getCout PRIX renvoie le prix")
    void shouldGetCoutPrix() {
        assertEquals(0.0, corr.getCout(TypeCout.PRIX));
    }

    @Test
    @DisplayName("toString contient la ville et les deux modalites")
    void shouldToStringContainInfo() {
        String s = corr.toString();
        assertTrue(s.contains("Lille"));
        assertTrue(s.contains("TRAIN"));
        assertTrue(s.contains("BUS"));
    }

    @Test
    @DisplayName("equals renvoie true pour deux correspondances identiques")
    void shouldBeEqualWhenSameValues() {
        Correspondance corr2 = new Correspondance(new Ville("Lille"), ModaliteTransport.TRAIN, ModaliteTransport.BUS,
                15, 0.2, 0);
        assertEquals(corr, corr2);
    }

    @Test
    @DisplayName("equals renvoie false si la ville est differente")
    void shouldNotBeEqualWhenDifferentVille() {
        Correspondance corr2 = new Correspondance(new Ville("Paris"), ModaliteTransport.TRAIN, ModaliteTransport.BUS,
                15, 0.2, 0);
        assertNotEquals(corr, corr2);
    }

    @Test
    @DisplayName("equals renvoie false si la modalite d'arrivee est differente")
    void shouldNotBeEqualWhenDifferentModaliteArrivee() {
        Correspondance corr2 = new Correspondance(new Ville("Lille"), ModaliteTransport.AVION, ModaliteTransport.BUS,
                15, 0.2, 0);
        assertNotEquals(corr, corr2);
    }

    @Test
    @DisplayName("equals renvoie false si la duree est differente")
    void shouldNotBeEqualWhenDifferentDuree() {
        Correspondance corr2 = new Correspondance(new Ville("Lille"), ModaliteTransport.TRAIN, ModaliteTransport.BUS,
                30, 0.2, 0);
        assertNotEquals(corr, corr2);
    }

    @Test
    @DisplayName("equals renvoie true pour la meme instance")
    void shouldBeEqualWhenSameInstance() {
        assertEquals(corr, corr);
    }

    @Test
    @DisplayName("equals renvoie false pour null")
    void shouldNotBeEqualWhenNull() {
        assertNotEquals(corr, null);
    }
    
    @Test
    @DisplayName("setVille change la ville")
    void shouldSetVille() {
        Ville paris = new Ville("Paris");
        corr.setVille(paris);
        assertEquals(paris, corr.getVille());
    }

    @Test
    @DisplayName("setModaliteArrivee change la modalite d'arrivee")
    void shouldSetModaliteArrivee() {
        corr.setModaliteArrivee(ModaliteTransport.AVION);
        assertEquals(ModaliteTransport.AVION, corr.getModaliteArrivee());
    }

    @Test
    @DisplayName("equals renvoie false si un autre type d'objet")
    void shouldNotBeEqualToOtherType() {
        assertNotEquals(corr, "une chaine");
    }

    @Test
    @DisplayName("hashCode est identique pour deux correspondances egales")
    void shouldHaveSameHashCodeWhenEqual() {
        Correspondance corr2 = new Correspondance(new Ville("Lille"), ModaliteTransport.TRAIN, ModaliteTransport.BUS,
                15, 0.2, 0);
        assertEquals(corr.hashCode(), corr2.hashCode());
    }
}
