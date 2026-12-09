package fr.ulille.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Plateforme;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Tests complementaires (JUnit 5) couvrant les branches de validation et
 * d'affichage de {@link DataParser} non couvertes par {@code DataParserTest}.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class DataParserExtraTest {

    @Test
    @DisplayName("estValide rejette une ligne avec une donnee negative")
    void shouldRejectNegativeValue() {
        String[] champs = {"Lille", "Paris", "TRAIN", "-10", "0.65", "20"};
        assertThrows(DonneeInvalideException.class, () -> DataParser.estValide(champs, 0));
    }

    @Test
    @DisplayName("estValide rejette une modalite de transport inexistante")
    void shouldRejectUnknownModalite() {
        String[] champs = {"Lille", "Paris", "FUSEE", "10", "0.65", "20"};
        assertThrows(DonneeInvalideException.class, () -> DataParser.estValide(champs, 0));
    }

    @Test
    @DisplayName("estValide rejette une ligne avec un champ vide")
    void shouldRejectEmptyField() {
        String[] champs = {"Lille", "", "TRAIN", "10", "0.65", "20"};
        assertThrows(DonneeInvalideException.class, () -> DataParser.estValide(champs, 0));
    }

    @Test
    @DisplayName("parserDonnees propage l'exception sur une ligne invalide")
    void shouldRethrowOnInvalidLine() {
        String[] data = {"Lille;Paris;TRAIN;-10;0.65;20"};
        assertThrows(DonneeInvalideException.class, () -> DataParser.parserDonnees(data));
    }

    @Test
    @DisplayName("afficherVoyageFiltre s'execute sans erreur sur un voyage multimodal")
    void shouldDisplayFilteredVoyage() {
        Ville lille = new Ville("Lille");
        Ville paris = new Ville("Paris");
        Ville lyon = new Ville("Lyon");
        Voyage voyage = new Voyage();
        voyage.ajouterArete(new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50));
        voyage.ajouterArete(new Arete(paris, lyon, ModaliteTransport.AVION, 50, 100, 90));

        assertDoesNotThrow(() -> DataParser.afficherVoyageFiltré(voyage));
    }
}
