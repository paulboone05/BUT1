package fr.ulille.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests de l'utilitaire {@link Normalisation}.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
class NormalisationTest {

    @Test
    @DisplayName("sansAccent renvoie null quand l'entree est null")
    void shouldReturnNullWhenInputNull() {
        assertNull(Normalisation.sansAccent(null));
    }

    @Test
    @DisplayName("sansAccent supprime les accents d'une chaine")
    void shouldRemoveAccents() {
        assertEquals("Saint-Etienne", Normalisation.sansAccent("Saint-Étienne"));
    }

    @Test
    @DisplayName("sansAccent gere les minuscules accentuees")
    void shouldRemoveLowerCaseAccents() {
        assertEquals("eeeaeu", Normalisation.sansAccent("éèêàëü"));
    }

    @Test
    @DisplayName("sansAccent laisse une chaine sans accent inchangee")
    void shouldKeepPlainStringUnchanged() {
        assertEquals("Paris", Normalisation.sansAccent("Paris"));
    }

    @Test
    @DisplayName("sansAccent gere la chaine vide")
    void shouldHandleEmptyString() {
        assertEquals("", Normalisation.sansAccent(""));
    }
}
