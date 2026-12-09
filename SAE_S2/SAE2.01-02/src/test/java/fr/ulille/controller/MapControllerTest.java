package fr.ulille.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.modele.Voyage;

/**
 * Tests des branches de garde de {@link MapController} qui ne sollicitent ni la
 * {@code MapView} ni le toolkit JavaFX (entrees nulles, etat vide).
 * <p>
 * Les chemins de dessin (lignes, marqueurs, {@code Platform.runLater}) sont lies
 * a JavaFX/mapjfx et ne sont pas couverts ici : ils necessiteraient un runtime
 * JavaFX headless ou un mock de {@code MapView}.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class MapControllerTest {

    private MapController controller;

    @BeforeEach
    void initTest() {
        // mapView = null : aucun des cas testes ci-dessous ne l'utilise.
        controller = new MapController(null, new HashMap<>());
    }

    @Test
    @DisplayName("estAffiche renvoie false quand aucun trajet n'est affiche")
    void shouldNotBeDisplayedWhenEmpty() {
        assertFalse(controller.estAffiche(new Voyage()));
    }

    @Test
    @DisplayName("afficherTrajet(null) ne fait rien et ne leve pas d'exception")
    void shouldHandleNullOnAfficher() {
        assertDoesNotThrow(() -> controller.afficherTrajet(null));
    }

    @Test
    @DisplayName("ajouterTrajet(null) est ignore sans exception")
    void shouldHandleNullOnAjouter() {
        assertDoesNotThrow(() -> controller.ajouterTrajet(null));
    }

    @Test
    @DisplayName("clearTrajet sur une carte vide ne leve pas d'exception")
    void shouldClearWhenEmpty() {
        assertDoesNotThrow(() -> controller.clearTrajet());
    }

    @Test
    @DisplayName("retirerTrajet d'un voyage absent ne leve pas d'exception")
    void shouldHandleRemoveAbsent() {
        assertDoesNotThrow(() -> controller.retirerTrajet(new Voyage()));
    }

    @Test
    @DisplayName("un voyage reste non affiche apres afficherTrajet(null)")
    void shouldStayNotDisplayedAfterNull() {
        controller.afficherTrajet(null);
        assertFalse(controller.estAffiche(new Voyage()));
    }
}
