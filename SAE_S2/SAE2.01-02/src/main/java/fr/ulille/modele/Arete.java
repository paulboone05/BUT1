package fr.ulille.modele;

import java.io.Serializable;
import java.util.Objects;

import fr.ulille.but.sae_s2_2026.Connexion;
import fr.ulille.but.sae_s2_2026.Lieu;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;

/**
 * Une connexion entre deux lieux avec une modalite de transport et ses couts.
 * Implemente l'interface Connexion de la librairie.
 *
 * <p>
 * Implemente {@link Serializable} pour permettre la sauvegarde des voyages
 * (favoris, historique) via le mecanisme de serialisation Java.
 *
 * @author Mathias Thiebaut
 * @version 1.1
 * @since 2026/05/05
 */
public class Arete implements Connexion, Serializable {

    private static final long serialVersionUID = 1L;

    /** Lieu de départ de l'arête. */
    private Lieu depart;
    /** Lieu d'arrivée de l'arête. */
    private Lieu arrivee;
    /** Modalité de transport empruntée. */
    private ModaliteTransport modalite;
    /** Durée du trajet en minutes. */
    private int duree;
    /** Émissions de CO2 en kg. */
    private double co2;
    /** Prix du trajet en euros. */
    private int price;

    /**
     * Cree une nouvelle arete entre deux lieux.
     *
     * @param depart   le lieu de depart
     * @param arrivee  le lieu d'arrivee
     * @param modalite le moyen de transport utilise
     * @param duree    la duree en minutes
     * @param co2      les emissions en kg CO2
     * @param price    le prix en euros
     */
    public Arete(Lieu depart, Lieu arrivee, ModaliteTransport modalite, int duree, double co2, int price) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.modalite = modalite;
        this.duree = duree;
        this.co2 = co2;
        this.price = price;
    }

    /**
     * Constructeur qui crée une arete avec seulement un départ et une arrivée et
     * tout le reste a null
     * 
     * @param depart  le lieu de depart
     * @param arrivee le lieu d'arrivee
     */
    public Arete(Lieu depart, Lieu arrivee) {
        this(depart, arrivee, null, 0, 0, 0);
    }

    /**
     * Renvoie le lieu de depart de l'arete.
     *
     * @return le lieu de depart
     */
    public Lieu getDepart() {
        return depart;
    }

    /**
     * Change le lieu de depart de l'arete.
     *
     * @param depart le nouveau lieu de depart
     */
    public void setDepart(Lieu depart) {
        this.depart = depart;
    }

    /**
     * Renvoie le lieu d'arrivee de l'arete.
     *
     * @return le lieu d'arrivee
     */
    public Lieu getArrivee() {
        return arrivee;
    }

    /**
     * Change le lieu d'arrivee de l'arete.
     *
     * @param arrivee le nouveau lieu d'arrivee
     */
    public void setArrivee(Lieu arrivee) {
        this.arrivee = arrivee;
    }

    /**
     * Renvoie la modalite de transport de l'arete.
     *
     * @return la modalite de transport
     */
    public ModaliteTransport getModalite() {
        return modalite;
    }

    /**
     * Change la modalite de transport de l'arete.
     *
     * @param transport la nouvelle modalite de transport
     */
    public void setTransport(ModaliteTransport transport) {
        this.modalite = transport;
    }

    /**
     * Renvoie la duree du trajet en minutes.
     *
     * @return la duree en minutes
     */
    public int getDuree() {
        return duree;
    }

    /**
     * Change la duree du trajet.
     *
     * @param duree la nouvelle duree en minutes
     */
    public void setDuree(int duree) {
        this.duree = duree;
    }

    /**
     * Renvoie les emissions de CO2 du trajet.
     *
     * @return les emissions en kg CO2
     */
    public double getCo2() {
        return co2;
    }

    /**
     * Change les emissions de CO2 du trajet.
     *
     * @param co2 les nouvelles emissions en kg CO2
     */
    public void setCo2(double co2) {
        this.co2 = co2;
    }

    /**
     * Renvoie le prix du trajet en euros.
     *
     * @return le prix en euros
     */
    public int getPrice() {
        return price;
    }

    /**
     * Change le prix du trajet.
     *
     * @param price le nouveau prix en euros
     */
    public void setPrice(int price) {
        this.price = price;
    }

    /**
     * Compare deux aretes sur l'ensemble de leurs caracteristiques
     * (depart, arrivee, modalite, duree, co2, prix).
     *
     * @param obj l'objet a comparer
     * @return true si les deux aretes sont identiques
     */
    @Override
    public boolean equals(Object obj) {
        boolean egal;
        if (this == obj) {
            egal = true;
        } else if (obj == null || this.getClass() != obj.getClass()) {
            egal = false;
        } else {
            Arete other = (Arete) obj;
            egal = this.duree == other.duree
                    && this.price == other.price
                    && Double.compare(this.co2, other.co2) == 0
                    && this.modalite == other.modalite
                    && Objects.equals(this.depart, other.depart)
                    && Objects.equals(this.arrivee, other.arrivee);
        }
        return egal;
    }

    @Override
    public int hashCode() {
        return Objects.hash(depart, arrivee, modalite, duree, co2, price);
    }

    /**
     * Renvoie un string qui decrit l'arete avec son depart, arrivee et modalite.
     *
     * @return la chaine de description
     */
    public String toString() {
        return "[" + this.depart.toString() + " --> " + this.arrivee.toString() + " {" + this.modalite + "}]";
    }
}
