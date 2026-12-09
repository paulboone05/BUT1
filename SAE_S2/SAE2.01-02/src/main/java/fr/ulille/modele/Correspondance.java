package fr.ulille.modele;

import java.util.Objects;

import fr.ulille.but.sae_s2_2026.Lieu;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

/**
 * Un changement de modalite de transport dans une ville.
 * <p>
 * Represente le fait de passer d'un moyen de transport A a un moyen B
 * dans une meme ville, avec les couts associes (duree, CO2, prix).
 * </p>
 *
 * @author Mathias Thiebaut
 * @version 2.0
 * @since 2026/05/19
 */
public class Correspondance {

    private Lieu ville;
    private ModaliteTransport modaliteArrivee;
    private ModaliteTransport modaliteDepart;
    private int duree;
    private double co2;
    private int prix;

    /**
     * Cree une nouvelle correspondance dans une ville entre deux modalites.
     *
     * @param ville           la ville ou a lieu le changement de transport
     * @param modaliteArrivee la modalite avec laquelle on arrive
     * @param modaliteDepart  la modalite avec laquelle on repart
     * @param duree           la duree du changement en minutes
     * @param co2             les emissions de CO2 en kg
     * @param prix            le prix de la correspondance en euros
     */
    public Correspondance(Lieu ville, ModaliteTransport modaliteArrivee, ModaliteTransport modaliteDepart, int duree,
            double co2, int prix) {
        this.ville = ville;
        this.modaliteArrivee = modaliteArrivee;
        this.modaliteDepart = modaliteDepart;
        this.duree = duree;
        this.co2 = co2;
        this.prix = prix;
    }

    /**
     * Renvoie la ville de la correspondance.
     *
     * @return le lieu de la correspondance
     */
    public Lieu getVille() {
        return this.ville;
    }

    /**
     * Renvoie le nom de la ville de la correspondance.
     *
     * @return le nom du lieu de la correspondance
     */
    public String getVilleNom() {
        String nom;
        if (this.ville instanceof Ville) {
            nom = ((Ville) this.ville).getName();
        } else {
            nom = this.ville.toString();
        }
        return nom;
    }

    /**
     * Change la ville de la correspondance.
     *
     * @param ville le nouveau lieu
     */
    public void setVille(Lieu ville) {
        this.ville = ville;
    }

    /**
     * Renvoie la modalite de transport a l'arrivee.
     *
     * @return la modalite d'arrivee
     */
    public ModaliteTransport getModaliteArrivee() {
        return this.modaliteArrivee;
    }

    /**
     * Change la modalite de transport a l'arrivee.
     *
     * @param modaliteArrivee la nouvelle modalite d'arrivee
     */
    public void setModaliteArrivee(ModaliteTransport modaliteArrivee) {
        this.modaliteArrivee = modaliteArrivee;
    }

    /**
     * Renvoie la modalite de transport au depart.
     *
     * @return la modalite de depart
     */
    public ModaliteTransport getModaliteDepart() {
        return this.modaliteDepart;
    }

    /**
     * Change la modalite de transport au depart.
     *
     * @param modaliteDepart la nouvelle modalite de depart
     */
    public void setModaliteDepart(ModaliteTransport modaliteDepart) {
        this.modaliteDepart = modaliteDepart;
    }

    /**
     * Renvoie la duree de la correspondance en minutes.
     *
     * @return la duree en minutes
     */
    public int getDuree() {
        return this.duree;
    }

    /**
     * Change la duree de la correspondance.
     *
     * @param duree la nouvelle duree en minutes
     */
    public void setDuree(int duree) {
        this.duree = duree;
    }

    /**
     * Renvoie les emissions de CO2 de la correspondance.
     *
     * @return les emissions en kg CO2
     */
    public double getCo2() {
        return this.co2;
    }

    /**
     * Change les emissions de CO2 de la correspondance.
     *
     * @param co2 les nouvelles emissions en kg CO2
     */
    public void setCo2(double co2) {
        this.co2 = co2;
    }

    /**
     * Renvoie le prix de la correspondance en euros.
     *
     * @return le prix en euros
     */
    public int getPrix() {
        return this.prix;
    }

    /**
     * Change le prix de la correspondance.
     *
     * @param prix le nouveau prix en euros
     */
    public void setPrix(int prix) {
        this.prix = prix;
    }

    /**
     * Renvoie le cout de la correspondance selon le critere demande.
     *
     * @param type le type de cout voulu (TEMPS, CO2 ou PRIX)
     * @return la valeur du cout correspondant
     */
    public double getCout(TypeCout type) {
        double cout;
        if (type == TypeCout.TEMPS) {
            cout = this.duree;
        } else if (type == TypeCout.CO2) {
            cout = this.co2;
        } else {
            cout = this.prix;
        }
        return cout;
    }

    /**
     * Renvoie une chaine qui decrit la correspondance.
     *
     * @return la chaine de description
     */
    @Override
    public String toString() {
        return "Correspondance[" + this.ville + ", " + this.modaliteArrivee + "->" + this.modaliteDepart + "]";
    }

    /**
     * Verifie si deux correspondances sont egales (meme ville, memes modalites et
     * memes couts).
     *
     * @param obj l'objet a comparer
     * @return true si les deux correspondances sont egales
     */
    @Override
    public boolean equals(Object obj) {
        boolean egal;
        if (this == obj) {
            egal = true;
        } else if (obj == null || this.getClass() != obj.getClass()) {
            egal = false;
        } else {
            Correspondance autre = (Correspondance) obj;
            egal = this.duree == autre.duree
                    && this.prix == autre.prix
                    && Double.compare(this.co2, autre.co2) == 0
                    && this.modaliteArrivee == autre.modaliteArrivee
                    && this.modaliteDepart == autre.modaliteDepart
                    && Objects.equals(this.ville, autre.ville);
        }
        return egal;
    }

    /**
     * Calcule le code de hachage de la correspondance, en coherence avec
     * {@link #equals(Object)} (memes attributs pris en compte).
     *
     * @return le code de hachage de la correspondance
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.ville, this.modaliteArrivee, this.modaliteDepart,
                this.duree, this.co2, this.prix);
    }
}
