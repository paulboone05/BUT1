package fr.ulille.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import fr.ulille.but.sae_s2_2026.Chemin;
import fr.ulille.but.sae_s2_2026.Connexion;
import fr.ulille.but.sae_s2_2026.Lieu;

/**
 * Un voyage qui va d'un lieu a un autre, compose d'une liste d'Arete (les
 * etapes).
 *
 * <p>
 * Implemente {@link Serializable} pour permettre la sauvegarde des voyages
 * (favoris, historique) via la serialisation.
 *
 * @author Mathias Thiebaut &amp; Lucas Dubois
 * @version 2.1
 * @since 2026/04/19
 */
public class Voyage implements Chemin, Serializable {

    private static final long serialVersionUID = 1L;

    /** Liste ordonnée des arêtes composant le voyage. */
    private ArrayList<Arete> aretes;

    /**
     * CO2 du trajet le plus polluant proposé lors de la recherche qui a mené
     * à la validation de ce voyage. Sert au calcul du CO2 évité dans les
     * statistiques. Vaut 0 si inconnu (anciens fichiers de sauvegarde).
     */
    private double co2PireRecherche;

    /**
     * Cree un voyage vide.
     */
    public Voyage() {
        this.aretes = new ArrayList<Arete>();
    }

    /**
     * Cree un voyage a partir d'une liste d'etapes deja remplie.
     *
     * @param aretes les etapes du voyage dans l'ordre
     */
    public Voyage(ArrayList<Arete> aretes) {
        this.aretes = aretes;
    }

    /**
     * Cree un voyage a partir d'une liste de Connexion.
     *
     * @param connexions La liste des Connexions
     */
    public Voyage(List<Connexion> connexions) {
        this.aretes = new ArrayList<Arete>();
        for (Connexion c : connexions) {
            if (c instanceof Arete) {
                this.aretes.add((Arete) c);
            }
        }
    }

    /**
     * Cree un voyage a partir d'un objet Chemin.
     * 
     * @param chemin Le chemin extrait du graphe
     */
    public Voyage(Chemin chemin) {
        this.aretes = new ArrayList<Arete>();
        for (Connexion c : chemin.aretes()) {
            if (c instanceof Arete) {
                this.aretes.add((Arete) c);
            }
        }
    }

    /**
     * Ajoute une etape a la fin du voyage.
     *
     * @param a la connexion a ajouter
     */
    public void ajouterArete(Arete a) {
        this.aretes.add(a);
    }

    /**
     * Renvoie la liste des etapes du voyage.
     *
     * @return la liste des aretes
     */
    public List<Connexion> aretes() {
        return new ArrayList<Connexion>(this.aretes);
    }

    /**
     * Renvoie la liste des etapes du voyage.
     *
     * @return la liste des aretes
     */
    public List<Arete> getAretes() {
        return this.aretes;
    }

    /**
     * Renvoie le lieu de depart du voyage, ou null si le voyage est vide.
     *
     * @return le lieu de depart
     */
    public Lieu getDepart() {
        Lieu depart = null;
        if (!this.aretes.isEmpty()) {
            depart = this.aretes.get(0).getDepart();
        }
        return depart;
    }

    /**
     * Renvoie le lieu d'arrivee du voyage, ou null si le voyage est vide.
     *
     * @return le lieu d'arrivee
     */
    public Lieu getArrivee() {
        Lieu arrivee = null;
        if (!this.aretes.isEmpty()) {
            arrivee = this.aretes.get(this.aretes.size() - 1).getArrivee();
        }
        return arrivee;
    }

    /**
     * Additionne le cout de chaque etape selon le type donne et renvoie le total.
     *
     * @param type le type de cout a additionner (CO2, TEMPS ou PRIX)
     * @return le cout total, 0 si le voyage est vide
     */
    public double coutTotal(TypeCout type) {
        double total = 0;
        for (int i = 0; i < this.aretes.size(); i++) {
            Arete a = this.aretes.get(i);
            if (type == TypeCout.TEMPS) {
                total += a.getDuree();
            } else if (type == TypeCout.CO2) {
                total += a.getCo2();
            } else if (type == TypeCout.PRIX) {
                total += a.getPrice();
            }
        }
        return total;
    }

    /**
     * Fonction inutilisée, temporairement pour remplir les contraintes de
     * l'interface Chemin
     *
     * @return 0.0
     */
    public double poids() {
        return 0.0;
    }

    /**
     * Renvoie le CO2 du pire trajet propose lors de la recherche d'origine.
     *
     * @return le CO2 du pire trajet, ou 0 si inconnu
     */
    public double getCo2PireRecherche() {
        return co2PireRecherche;
    }

    /**
     * Enregistre le CO2 du pire trajet propose lors de la recherche d'origine.
     *
     * @param co2Pire le CO2 du trajet le plus polluant des resultats
     */
    public void setCo2PireRecherche(double co2Pire) {
        this.co2PireRecherche = co2Pire;
    }

    /**
     * Renvoie une chaine qui decrit le voyage avec ses etapes.
     *
     * @return la chaine de description
     */
    @Override
    public String toString() {
        if (this.aretes.isEmpty()) {
            return "Voyage[vide]";
        }
        String s = "Voyage[" + this.getDepart().toString();
        for (int i = 0; i < this.aretes.size(); i++) {
            s += " -> " + this.aretes.get(i).getArrivee().toString();
        }
        s += "]";
        return s;
    }

    /**
     * Renvoie une liste des voyages qui rentrent dans les bornes passées en
     * paramètres.
     *
     * @param chemins liste des chemins a trier
     * @param critere critere a borner
     * @param borne   valeur maximale autorisee
     * @return la liste des voyages qui respectent la borne
     */
    public static ArrayList<Voyage> filtrerParBorne(List<Voyage> chemins, TypeCout critere, double borne) {

        ArrayList<Voyage> voyagesFinaux = new ArrayList<>();
        for (Chemin ch : chemins) {
            Voyage v = new Voyage(ch);

            if (v.coutTotal(critere) <= borne) {
                voyagesFinaux.add(v);
            } else {
                System.out.println("Voyage écarté (Dépasse la borne) : " + v.coutTotal(critere));
            }
        }

        return voyagesFinaux;
    }

    /**
     * Indique si les couts totaux du voyage restent dans les bornes fournies
     * pour les trois criteres (temps, CO2, prix).
     *
     * @param minTemps la duree minimale acceptee
     * @param maxTemps la duree maximale acceptee
     * @param minCo2   les emissions minimales acceptees
     * @param maxCo2   les emissions maximales acceptees
     * @param minPrix  le prix minimal accepte
     * @param maxPrix  le prix maximal accepte
     * @return true si tous les couts sont dans leurs bornes respectives
     */
    public boolean respecteBornes(double minTemps, double maxTemps, double minCo2, double maxCo2, double minPrix,
            double maxPrix) {

        double temps = coutTotal(TypeCout.TEMPS);
        double co2 = coutTotal(TypeCout.CO2);
        double prix = coutTotal(TypeCout.PRIX);

        return temps >= minTemps && temps <= maxTemps
                && co2 >= minCo2 && co2 <= maxCo2
                && prix >= minPrix && prix <= maxPrix;
    }

    /**
     * Deux voyages sont egaux s'ils ont exactement la meme suite d'aretes.
     * Utilise notamment pour eviter les doublons dans les favoris/historique.
     *
     * @param obj l'objet a comparer
     * @return true si les deux voyages ont les memes etapes
     */
    @Override
    public boolean equals(Object obj) {
        boolean egal;
        if (this == obj) {
            egal = true;
        } else if (obj == null || this.getClass() != obj.getClass()) {
            egal = false;
        } else {
            Voyage other = (Voyage) obj;
            egal = this.aretes.equals(other.aretes);
        }
        return egal;
    }

    @Override
    public int hashCode() {
        return this.aretes.hashCode();
    }

}
