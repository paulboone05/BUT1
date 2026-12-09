package fr.ulille.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;

/**
 * Tests du filtrage de voyages par borne de cout ({@link Voyage#filtrerParBorne}).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class FiltrageBorneTest {

    private Voyage voyageCher;
    private Voyage voyagePasCher;

    @BeforeEach
    void initTest() {
        voyageCher = new Voyage();
        voyageCher.ajouterArete(
                new Arete(new Ville("A"), new Ville("B"), ModaliteTransport.TRAIN, 10, 1.0, 150));

        voyagePasCher = new Voyage();
        voyagePasCher.ajouterArete(
                new Arete(new Ville("A"), new Ville("B"), ModaliteTransport.TRAIN, 10, 1.0, 50));
    }

    @Test
    @DisplayName("filtrerParBorne ne garde que les voyages sous la borne de prix")
    void shouldKeepOnlyVoyagesUnderPriceBorne() {
        List<Voyage> chemins = List.of(voyageCher, voyagePasCher);

        ArrayList<Voyage> resultats = Voyage.filtrerParBorne(chemins, TypeCout.PRIX, 100.0);

        assertEquals(1, resultats.size());
    }

    @Test
    @DisplayName("filtrerParBorne conserve le voyage dont le prix respecte la borne")
    void shouldKeepTheCheapVoyage() {
        List<Voyage> chemins = List.of(voyageCher, voyagePasCher);

        ArrayList<Voyage> resultats = Voyage.filtrerParBorne(chemins, TypeCout.PRIX, 100.0);

        assertEquals(50.0, resultats.get(0).coutTotal(TypeCout.PRIX));
    }
}
