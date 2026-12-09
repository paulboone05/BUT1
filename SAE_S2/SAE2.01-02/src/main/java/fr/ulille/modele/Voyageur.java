package fr.ulille.modele;

import java.util.Objects;

/**
 * Un utilisateur de l'appli. Il a un nom et un critere a optimiser.
 *
 * @author Mathias Thiebaut
 * @version 1.0
 * @since 2026/04/15
 */
public class Voyageur {

    private String nom;
    private double poidsTemps;
    private double poidsCo2;
    private double poidsPrix;

    /**
     * Cree un nouveau voyageur.
     * <b> Le total de poidsTemps + poidsCo2 + poidsPrix doit faire 1 </b>
     * 
     * @param nom        nom du voyageur
     * @param poidsTemps poids du temps ( &le;1 )
     * @param poidsCo2   poids du co2 ( &le;1 )
     * @param poidsPrix  poids du prix ( &le;1 )
     */
    public Voyageur(String nom, double poidsTemps, double poidsCo2, double poidsPrix) throws IllegalArgumentException {
        this.nom = nom;
        if (Math.abs(poidsCo2 + poidsPrix + poidsTemps - 1.0) > 0.0001) {
            throw new IllegalArgumentException(
                    "Les poids doivent sommer à 1.0, valeur reçue : " + (poidsCo2 + poidsPrix + poidsTemps));
        }
        this.poidsTemps = poidsTemps;
        this.poidsCo2 = poidsCo2;
        this.poidsPrix = poidsPrix;
    }

    /**
     * Renvoie le nom du voyageur.
     *
     * @return le nom
     */
    public String getNom() {
        return this.nom;
    }

    /**
     * Change le nom du voyageur.
     *
     * @param nom le nouveau nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * Renvoie une chaine qui decrit le voyageur.
     *
     * @return la chaine de description
     */
    @Override
    public String toString() {
        return "Voyageur[" + this.nom + "]";
    }

    /**
     * Renvoie le poids du critère temps.
     *
     * @return le poids accordé au critère temps
     */
    public double getPoidsTemps() {
        return poidsTemps;
    }

    /**
     * Modifie le poids du critère temps.
     *
     * @param poidsTemps le nouveau poids du critère temps
     */
    public void setPoidsTemps(double poidsTemps) {
        this.poidsTemps = poidsTemps;
    }

    /**
     * Renvoie le poids du critère CO2.
     *
     * @return le poids accordé au critère CO2
     */
    public double getPoidsCo2() {
        return poidsCo2;
    }

    /**
     * Modifie le poids du critère CO2.
     *
     * @param poidsCo2 le nouveau poids du critère CO2
     */
    public void setPoidsCo2(double poidsCo2) {
        this.poidsCo2 = poidsCo2;
    }

    /**
     * Renvoie le poids du critère prix.
     *
     * @return le poids accordé au critère prix
     */
    public double getPoidsPrix() {
        return poidsPrix;
    }

    /**
     * Modifie le poids du critère prix.
     *
     * @param poidsPrix le nouveau poids du critère prix
     */
    public void setPoidsPrix(double poidsPrix) {
        this.poidsPrix = poidsPrix;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((nom == null) ? 0 : nom.hashCode());
        long temp;
        temp = Double.doubleToLongBits(poidsTemps);
        result = prime * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(poidsCo2);
        result = prime * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(poidsPrix);
        result = prime * result + (int) (temp ^ (temp >>> 32));
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        boolean egal;
        if (this == obj) {
            egal = true;
        } else if (obj == null || getClass() != obj.getClass()) {
            egal = false;
        } else {
            Voyageur other = (Voyageur) obj;
            egal = Double.doubleToLongBits(poidsTemps) == Double.doubleToLongBits(other.poidsTemps)
                    && Double.doubleToLongBits(poidsCo2) == Double.doubleToLongBits(other.poidsCo2)
                    && Double.doubleToLongBits(poidsPrix) == Double.doubleToLongBits(other.poidsPrix)
                    && Objects.equals(nom, other.nom);
        }
        return egal;
    }

}
