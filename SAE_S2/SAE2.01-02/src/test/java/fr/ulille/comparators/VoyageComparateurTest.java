package fr.ulille.comparators;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Collections;

import fr.ulille.modele.Arete;
import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

class VoyageComparateurTest {

    private Ville v1;
    private Ville v2;
    private Voyage vCher;
    private Voyage vPasCher;

    @BeforeEach
    void initTest() {
        v1 = new Ville("A");
        v2 = new Ville("B");

        vCher = new Voyage();
        vCher.ajouterArete(new Arete(v1, v2, ModaliteTransport.TRAIN, 100, 5.0, 80));

        vPasCher = new Voyage();
        vPasCher.ajouterArete(new Arete(v1, v2, ModaliteTransport.TRAIN, 50, 2.0, 30));
    }

    @Test
    @DisplayName("le tri par TEMPS fonctionne")
    public void testTriParTemps() {
        ArrayList<Voyage> liste = new ArrayList<>();
        liste.add(vCher);
        liste.add(vPasCher);

        Collections.sort(liste, new ComparateurVoyage(0.5, 0.3, 0.2));

        assertEquals(vPasCher, liste.get(0));
    }

    @Test
    @DisplayName("compare renvoie negatif quand v1 moins cher que v2")
    void shouldReturnNegativeWhenCheaper() {
        ComparateurVoyage comp = new ComparateurVoyage(0.2,0.3,0.5);
        assertTrue(comp.compare(vPasCher, vCher) < 0);
    }

    @Test
    @DisplayName("compare renvoie positif quand v1 plus cher que v2")
    void shouldReturnPositiveWhenMoreExpensive() {
        ComparateurVoyage comp = new ComparateurVoyage(0.2,0.3,0.5);
        assertTrue(comp.compare(vCher, vPasCher) > 0);
    }
}