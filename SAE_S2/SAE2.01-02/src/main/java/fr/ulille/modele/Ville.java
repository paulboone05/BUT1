package fr.ulille.modele;

import java.io.Serializable;
import java.util.Objects;

import fr.ulille.but.sae_s2_2026.Lieu;

/**
 * Une ville du reseau de transport. Represente un lieu de depart, d'arrivee ou
 * d'etape.
 *
 * <p>
 * Implemente {@link Serializable} pour permettre la sauvegarde des voyages
 * (favoris, historique) la sérialisation.
 *
 * @author Mathias Thiebaut
 * @version 1.1
 * @since 2026/05/05
 */
public class Ville implements Lieu, Serializable {

    private static final long serialVersionUID = 1L;

    /** Nom de la ville. */
    private String name;

    /**
     * Cree une nouvelle ville avec le nom donne.
     *
     * @param name le nom de la ville
     */
    public Ville(String name) {
        this.name = name;
    }

    /**
     * Renvoie le nom de la ville.
     *
     * @return le nom
     */
    public String getName() {
        return name;
    }

    /**
     * Change le nom de la ville.
     *
     * @param name le nouveau nom
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Renvoie une chaine qui decrit la ville avec son nom entre parentheses.
     *
     * @return la chaine de description
     */
    @Override
    public String toString() {
        return "(" + this.name + ")";
    }

    /**
     * Verifie si deux villes sont egales en comparant leur nom.
     *
     * @param obj l'objet a comparer
     * @return true si les deux villes ont le meme nom
     */
    @Override
    public boolean equals(Object obj) {
        boolean egal;
        if (this == obj) {
            egal = true;
        } else if (obj == null || this.getClass() != obj.getClass()) {
            egal = false;
        } else {
            Ville other = (Ville) obj;
            egal = Objects.equals(this.name, other.name);
        }
        return egal;
    }

    @Override
    public int hashCode() {
        return this.name == null ? 0 : this.name.hashCode();
    }

}
