package fr.ulille.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;

import fr.ulille.modele.Plateforme;
import fr.ulille.modele.Ville;
import fr.ulille.util.DataParser;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class VilleInexistanteExceptionTest {

    private Plateforme plateforme;

    @BeforeAll
    public void init(){
        String[] data = new String[] {
                "Lille;Paris;TRAIN;66;0.65;20;",
                "Lille;Marseille;AVION;120;224;115;",
                "Lille;Marseille;AVION;120;224;115;",
                "Lille;Angers;TRAIN;153;1.5;55;",
                "Lille;Lyon;AVION;97;155;100;",
                "Paris;Marseille;TRAIN;232;2.26;90;",
                "Paris;Angers;TRAIN;79;0.78;35;",
                "Paris;Angers;BUS;199;9.95;15;",
                "Paris;Lyon;AVION;80;105;95;",
                "Paris;Lille;TRAIN;66;0.65;30;",
                "Marseille;Angers;AVION;102;203;120;",
                "Marseille;Lyon;BUS;234;11.7;25;",
                "Angers;Lyon;TRAIN;179;1.75;70;",
                "Angers;Paris;TRAIN;90;0.87;35;",
                "Lyon;Marseille;TRAIN;94;0.92;40;",
                "Lyon;Paris;TRAIN;140;1.37;75;",
                "Lyon;Lille;AVION;97;155;100;"
        };
        try {
            plateforme = DataParser.parserDonnees(data);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            System.exit(0);
        }
    }
    
    @Test
    public void shouldThrowException(){
        assertThrows(VilleInexistanteException.class,
             () -> plateforme.trouverVille("VilleInexistante"));
    }

    @Test
    public void shouldNotThrowException(){
        Ville ville = (Ville) plateforme.getLieux().get(1);
        assertDoesNotThrow(() -> plateforme.trouverVille(ville.getName()));
    }

    @Test
    @DisplayName("Le constructeur avec message fonctionne")
    void shouldCreateWithMessage() {
        VilleInexistanteException e = new VilleInexistanteException("ville test");
        assertEquals("ville test", e.getMessage());
    }

    @Test
    @DisplayName("Le constructeur sans argument fonctionne")
    void shouldCreateWithoutMessage() {
        VilleInexistanteException e = new VilleInexistanteException();
        assertNull(e.getMessage());
    }
}