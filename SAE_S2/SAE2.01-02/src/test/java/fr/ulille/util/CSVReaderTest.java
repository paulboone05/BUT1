package fr.ulille.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.FileNotFoundException;
import java.io.IOException;

public class CSVReaderTest {

    @Test
    @DisplayName("read renvoie les lignes du fichier reseau")
    void shouldReadReseau() throws IOException {
        String[] lignes = CSVReader.read("/fr/ulille/data/reseau.csv");
        assertTrue(lignes.length > 0);
    }

    @Test
    @DisplayName("read ignore les lignes vides")
    void shouldIgnoreEmptyLines() throws NullPointerException, IOException {
        String[] lignes = CSVReader.read("/fr/ulille/data/reseau.csv");
        for (int i = 0; i < lignes.length; i++) {
            assertFalse(lignes[i].isEmpty());
        }
    }

    @Test
    @DisplayName("read lance FileNotFoundException si fichier inexistant")
    void shouldThrowFileNotFoundException() {
        assertThrows(
            FileNotFoundException.class,
            () -> CSVReader.read("/fichier/inexistant.csv")
        );
    }

}