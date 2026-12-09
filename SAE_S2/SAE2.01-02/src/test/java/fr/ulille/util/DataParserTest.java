package fr.ulille.util;

import org.junit.Test;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.modele.Correspondance;
import fr.ulille.modele.Plateforme;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class DataParserTest {

    String[] data = new String[] {
            "Lille;Paris;TRAIN;66;0.65;20;",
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

    @Test
    public void testParserDonnees() {
        Plateforme p = null;
        try {
            p = DataParser.parserDonnees(data);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }
        
        assertEquals(16, p.getConnexions().size());
        assertEquals(5, p.getLieux().size());
    }

    @Test
    public void testFiltrerParModalite() {
        Plateforme p = null;
        try {
            p = DataParser.parserDonnees(data);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }
        Plateforme filtre = DataParser.filtrerParModalite(p, ModaliteTransport.TRAIN);
        assertEquals(9, filtre.getConnexions().size());
    }

    String[] dataCorrespondances = new String[] {
        "Paris;Train;Bus;25;0.1;3",
        "Paris;Train;Avion;60;0.2;12",
        "Lyon;Train;Bus;20;0.1;2",
        "Lyon;Train;Avion;50;0.1;10"
    };
    
    @Test
    public void testParserCorrespondances() {
        ArrayList<Correspondance> correspondances = null;
        try{
            correspondances = DataParser.parserCorrespondances(dataCorrespondances);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }
        assertEquals(4, correspondances.size());
    }

    @Test
    public void testParserCorrespondancesInvalide() {
        String[] dataInvalide = new String[] {
            "Paris;Train;Bus;-25;0.1;3",
            "Paris;;Bus;25;0.1;3"
        };
        ArrayList<Correspondance> correspondances = null;
        try{
            correspondances = DataParser.parserCorrespondances(dataInvalide);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }
        assertEquals(0, correspondances.size());
    }

    @Test
    public void testEstValideOk() {
        String[] champs = {"Lille", "Paris", "TRAIN", "66", "0.65", "20"};
        try {
            DataParser.estValide(champs, 0);
        } catch (Exception e) {
            fail("Ne devrait pas lancer d'exception");
        }
    }

    @Test
    public void testEstValidePasAssezDeChamps() {
        String[] champs = {"Lille", "Paris", "TRAIN"};
        assertThrows(Exception.class, () -> DataParser.estValide(champs, 0));
    }

    @Test
    public void testEstValideCorrespondancePasAssezDeChamps() {
        String[] champs = {"Paris", "Train"};
        assertThrows(DonneeInvalideException.class, () -> {
             DataParser.estValideCorrespondance(champs, 0);
        });
    }

}
