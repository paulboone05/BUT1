package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class TypeCoutTest {

    @Test
    @DisplayName("L'enum a bien 3 valeurs")
    void shouldHaveThreeValues() {
        assertEquals(3, TypeCout.values().length);
    }

    @Test
    @DisplayName("La valeur CO2 existe")
    void shouldHaveCO2() {
        assertNotNull(TypeCout.CO2);
    }

    @Test
    @DisplayName("La valeur TEMPS existe")
    void shouldHaveTemps() {
        assertNotNull(TypeCout.TEMPS);
    }

    @Test
    @DisplayName("La valeur PRIX existe")
    void shouldHavePrix() {
        assertNotNull(TypeCout.PRIX);
    }

    @Test
    @DisplayName("valueOf retrouve bien la valeur PRIX")
    void shouldFindPrixByName() {
        assertEquals(TypeCout.PRIX, TypeCout.valueOf("PRIX"));
    }
}
