package fr.ulille.comparators;

import java.util.Comparator;

import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Voyage;

/**
 * Comparateur de voyages basé sur un critère de coût.
 * Permet de comparer deux objets Voyage selon leur coût total.
 *
 * @author Lucas Dubois
 * @version 1.0
 * @since 08/05/2026
 */
public class ComparateurVoyage implements Comparator<Voyage> {

    private double poidsTemps;
    private double poidsCo2;
    private double poidsPrix;

    /**
     * Crée un comparateur de voyages pondérant les trois critères de coût.
     *
     * @param poidsTemps le poids accordé au temps
     * @param poidsCo2   le poids accordé aux émissions de CO2
     * @param poidsPrix  le poids accordé au prix
     */
    public ComparateurVoyage(double poidsTemps, double poidsCo2, double poidsPrix) {
        this.poidsTemps = poidsTemps;
        this.poidsCo2 = poidsCo2;
        this.poidsPrix = poidsPrix;
    }

    /**
     * Compare deux voyages selon leur coût total.
     *
     * @param v1 premier voyage
     * @param v2 second voyage
     * @return un entier négatif si v1 &lt; v2, positif si v1 &gt; v2, 0 si égalité
     */
    @Override
    public int compare(Voyage v1, Voyage v2) {
        double score1 = poidsTemps * v1.coutTotal(TypeCout.TEMPS)
                + poidsCo2 * v1.coutTotal(TypeCout.CO2)
                + poidsPrix * v1.coutTotal(TypeCout.PRIX);

        double score2 = poidsTemps * v2.coutTotal(TypeCout.TEMPS)
                + poidsCo2 * v2.coutTotal(TypeCout.CO2)
                + poidsPrix * v2.coutTotal(TypeCout.PRIX);

        return Double.compare(score1, score2);
    }
}
