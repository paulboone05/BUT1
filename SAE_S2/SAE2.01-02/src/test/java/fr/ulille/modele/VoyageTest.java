package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;

class VoyageTest {

    private Voyage voyage;
    private Ville lille;
    private Ville paris;
    private Ville lyon;
    private Arete a1;
    private Arete a2;

    @BeforeEach
    void initTest() {
        voyage = new Voyage();
        lille = new Ville("Lille");
        paris = new Ville("Paris");
        lyon = new Ville("Lyon");
        a1 = new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50);
        a2 = new Arete(paris, lyon, ModaliteTransport.TRAIN, 90, 2.0, 70);
    }

    @Test
    @DisplayName("Un voyage est vide")
    void shouldBeEmptyAtStart() {
        assertEquals(0, voyage.getAretes().size());
    }

    @Test
    @DisplayName("ajouterArete ajoute bien une etape")
    void shouldAddArete() {
        voyage.ajouterArete(a1);
        assertEquals(1, voyage.getAretes().size());
    }

    @Test
    @DisplayName("getDepart renvoie null si voyage vide")
    void shouldDepartBeNullWhenEmpty() {
        assertNull(voyage.getDepart());
    }

    @Test
    @DisplayName("getArrivee renvoie null si voyage vide")
    void shouldArriveeBeNullWhenEmpty() {
        assertNull(voyage.getArrivee());
    }

    @Test
    @DisplayName("getDepart renvoie le depart de la premiere arete")
    void shouldGetDepart() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals(lille, voyage.getDepart());
    }

    @Test
    @DisplayName("getArrivee renvoie l'arrivee de la derniere arete")
    void shouldGetArrivee() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals(lyon, voyage.getArrivee());
    }

    @Test
    @DisplayName("coutTotal renvoie 0 si voyage vide")
    void shouldCoutTotalBeZeroWhenEmpty() {
        assertEquals(0, voyage.coutTotal(TypeCout.TEMPS));
    }

    @Test
    @DisplayName("coutTotal additionne les durees")
    void shouldSumTemps() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals(150, voyage.coutTotal(TypeCout.TEMPS));
    }

    @Test
    @DisplayName("coutTotal additionne les CO2")
    void shouldSumCO2() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals(3.5, voyage.coutTotal(TypeCout.CO2));
    }

    @Test
    @DisplayName("coutTotal additionne les prix")
    void shouldSumPrix() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals(120, voyage.coutTotal(TypeCout.PRIX));
    }

    @Test
    @DisplayName("toString d'un voyage vide")
    void shouldToStringWhenEmpty() {
        assertEquals("Voyage[vide]", voyage.toString());
    }

    @Test
    @DisplayName("toString affiche les etapes")
    void shouldToStringWithSteps() {
        voyage.ajouterArete(a1);
        voyage.ajouterArete(a2);
        assertEquals("Voyage[(Lille) -> (Paris) -> (Lyon)]", voyage.toString());
    }
}
