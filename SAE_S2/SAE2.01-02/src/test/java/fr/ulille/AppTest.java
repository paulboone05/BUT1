package fr.ulille;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;
import fr.ulille.comparators.ComparateurVoyage;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.exception.VilleInexistanteException;
import fr.ulille.modele.Plateforme;
import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;
import fr.ulille.util.AlgorithmeKPCCEnhanced;
import fr.ulille.util.DataParser;

class AppTest {

    @Test
    void shouldRun() {
        assertTrue(true);
    }
    
    @Test
    @DisplayName("La recherche Paris->Marseille exclut l'avion hors borne CO2 et garde la route en train")
    void testRechercheVoyageParisMarseille() {

        String[] data = {
            "Paris;Lyon;TRAIN;40;1.0;120",
            "Lyon;Marseille;TRAIN;35;1.2;100",
            "Paris;Marseille;AVION;120;150;90"
        };

        String[] corres = {
            "Lyon;TRAIN;AVION;20;0.1;10"
        };

        Plateforme plateforme = null;
        try {
            plateforme = DataParser.parserDonnees(data);
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }

        try {
            plateforme.setCorrespondances(DataParser.parserCorrespondances(corres));
        }catch(DonneeInvalideException die){
            System.out.println("Erreur parsing données : " + die.getMessage());
            return;
        }

        MultiGrapheOrienteValue graphe =
                plateforme.construireGraphe(0.2, 0.3, 0.5);

        Ville depart = null;
        Ville arrivee = null;

        try {
            depart = plateforme.trouverVille("Paris");
            arrivee = plateforme.trouverVille("Marseille");
        } catch (VilleInexistanteException vie){
            vie.printStackTrace();
            return;
        }

        List<Voyage> chemins = null;

        try {
            chemins = AlgorithmeKPCCEnhanced.kpccEnhanced(plateforme, graphe, depart.getName(), arrivee.getName(),new ComparateurVoyage(0.2, 0.3, 0.5), 5, 0, 500, 0 , 10, 0 , 500);
        } catch (VilleInexistanteException vie){
            vie.printStackTrace();
            return;
        }

        assertFalse(chemins.isEmpty());

        // La route directe en AVION (CO2=150) depasse la borne maxCo2=10 et est
        // donc ecartee par respecteBornes : seule la route en TRAIN subsiste.
        ArrayList<Voyage> voyages =
                Voyage.filtrerParBorne(chemins, TypeCout.PRIX, 200);

        assertEquals(1, voyages.size());
    }

}