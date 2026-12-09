package fr.ulille.modele;

import java.io.IOException;
import java.util.List;

import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;
import fr.ulille.comparators.ComparateurVoyage;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.exception.VilleInexistanteException;
import fr.ulille.modele.Voyageur;
import fr.ulille.util.AlgorithmeKPCCEnhanced;
import fr.ulille.util.CSVReader;
import fr.ulille.util.DataParser;

/**
 * Point d'entree de la recherche de voyages : charge les donnees du reseau et
 * des correspondances, construit la plateforme puis interroge l'algorithme de
 * plus courts chemins selon les preferences de l'utilisateur.
 *
 * @author Lucas Dubois
 * @version 1.0
 * @since 2026/05/28
 */
public class MoteurRecherche {

    private static final String CHEMIN_RESEAU = "/fr/ulille/data/reseau.csv";

    private static final String CHEMIN_CORRESPONDANCES = "/fr/ulille/data/correspondances.csv";

    private final Plateforme plateforme;

    /**
     * Construit le moteur de recherche en chargeant les fichiers de donnees
     * (reseau et correspondances) puis en assemblant la plateforme.
     *
     * @throws IOException             si la lecture d'un fichier de donnees echoue
     * @throws DonneeInvalideException si les donnees lues sont invalides
     */
    public MoteurRecherche() throws IOException, DonneeInvalideException {

        String[] dataReseau = CSVReader.read(CHEMIN_RESEAU);

        String[] dataCorres = CSVReader.read(CHEMIN_CORRESPONDANCES);

        plateforme = DataParser.parserDonnees(dataReseau);

        plateforme.setCorrespondances(DataParser.parserCorrespondances(dataCorres));
    }

    /**
     * Recherche les meilleurs voyages entre deux villes selon les poids et les
     * bornes (min/max) fournis pour chaque critere.
     *
     * @param depart     le nom de la ville de depart
     * @param arrivee    le nom de la ville d'arrivee
     * @param poidsTemps le poids accorde au temps
     * @param poidsCo2   le poids accorde aux emissions de CO2
     * @param poidsPrix  le poids accorde au prix
     * @param minTemps   la duree minimale acceptee
     * @param maxTemps   la duree maximale acceptee
     * @param minCo2     les emissions minimales acceptees
     * @param maxCo2     les emissions maximales acceptees
     * @param minPrix    le prix minimal accepte
     * @param maxPrix    le prix maximal accepte
     * @return la liste des voyages retenus, tries du meilleur au moins bon
     * @throws VilleInexistanteException si une des villes n'existe pas dans le
     *                                   reseau
     */
    public List<Voyage> rechercher(String depart, String arrivee, double poidsTemps, double poidsCo2, double poidsPrix,
            double minTemps, double maxTemps, double minCo2, double maxCo2, double minPrix, double maxPrix)
            throws VilleInexistanteException {

        MultiGrapheOrienteValue graphe = plateforme.construireGraphe(poidsTemps, poidsCo2, poidsPrix);

        return AlgorithmeKPCCEnhanced.kpccEnhanced(plateforme, graphe, depart, arrivee,
                new ComparateurVoyage(poidsTemps, poidsCo2, poidsPrix), 10, minTemps, maxTemps, minCo2, maxCo2, minPrix,
                maxPrix);
    }

    /**
     * Recherche les meilleurs voyages pour un voyageur donne.
     *
     * @param voyageur le voyageur avec ses preferences de cout
     * @param depart   le nom de la ville de depart
     * @param arrivee  le nom de la ville d'arrivee
     * @param minTemps la duree minimale acceptee
     * @param maxTemps la duree maximale acceptee
     * @param minCo2   les emissions minimales acceptees
     * @param maxCo2   les emissions maximales acceptees
     * @param minPrix  le prix minimal accepte
     * @param maxPrix  le prix maximal accepte
     * @return la liste des voyages retenus, tries du meilleur au moins bon
     * @throws VilleInexistanteException si une des villes n'existe pas dans le
     *                                   reseau
     */
    public List<Voyage> rechercher(Voyageur voyageur, String depart, String arrivee, double minTemps, double maxTemps,
            double minCo2, double maxCo2, double minPrix, double maxPrix) throws VilleInexistanteException {

        return rechercher(depart, arrivee,
                voyageur.getPoidsTemps(), voyageur.getPoidsCo2(), voyageur.getPoidsPrix(),
                minTemps, maxTemps, minCo2, maxCo2, minPrix, maxPrix);
    }
}