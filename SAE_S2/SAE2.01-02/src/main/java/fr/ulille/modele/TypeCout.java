package fr.ulille.modele;

/**
 * Les 3 types de cout possibles pour une connexion.
 * CO2 est en kg, TEMPS est en minutes, PRIX est en euros.
 *
 * @author Mathias Thiebaut
 * @version 1.0
 * @since 2026/04/13
 */
public enum TypeCout {
    /** Émissions de CO2, exprimées en kilogrammes. */
    CO2,
    /** Durée du trajet, exprimée en minutes. */
    TEMPS,
    /** Prix du trajet, exprimé en euros. */
    PRIX;
}
