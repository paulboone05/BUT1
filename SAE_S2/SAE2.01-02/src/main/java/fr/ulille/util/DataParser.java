package fr.ulille.util;

import java.util.ArrayList;

import fr.ulille.but.sae_s2_2026.Connexion;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Correspondance;
import fr.ulille.modele.Plateforme;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Parseur de donnees brutes String[] vers objets Ville et Arete.
 * Gere la validation et le filtrage par modalite de transport.
 *
 * @author Paul Boone
 * @version 2.0
 * @since 2026/05/08
 */
public class DataParser {

    /** Classe utilitaire : pas d'instanciation. */
    private DataParser() {
    }

    /**
     * Parse un tableau de chaines et construit une Plateforme
     * contenant tous les Lieux et Connexions valides.
     * Les lignes invalides sont ignorees.
     *
     * @param data le tableau de chaines a parser
     * @return une Plateforme remplie avec les donnees valides
     * @throws DonneeInvalideException si une ligne de données est mal formée
     */
    public static Plateforme parserDonnees(String[] data) throws DonneeInvalideException {

        Plateforme plateforme = new Plateforme();
        ArrayList<Ville> villes = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            String[] champs = data[i].split(";");

            try {
                estValide(champs, i);
                Ville depart = null;
                Ville arrivee = null;

                for (int j = 0; j < villes.size(); j++) {

                    if (villes.get(j).getName().equals(champs[0])) {
                        depart = villes.get(j);
                    }
                }

                if (depart == null) {
                    depart = new Ville(champs[0]);
                    villes.add(depart);
                    plateforme.ajouterLieu(depart);
                }

                for (int j = 0; j < villes.size(); j++) {
                    if (villes.get(j).getName().equals(champs[1])) {
                        arrivee = villes.get(j);
                    }
                }

                if (arrivee == null) {
                    arrivee = new Ville(champs[1]);
                    villes.add(arrivee);
                    plateforme.ajouterLieu(arrivee);
                }

                ModaliteTransport modalite = ModaliteTransport.valueOf(champs[2]);
                int prix = Integer.parseInt(champs[3]);
                double co2 = Double.parseDouble(champs[4]);
                int duree = Integer.parseInt(champs[5]);
                Arete arete = new Arete(depart, arrivee, modalite, duree, co2, prix);
                plateforme.ajouterConnexion(arete);

            } catch (DonneeInvalideException die) {

                System.out.println("Erreur : " + die.getMessage());
                throw die;

            }
        }

        return plateforme;
    }

    /**
     * Verifie qu'une ligne de donnees est valide :
     * - au moins 6 champs
     * - aucun champ vide
     * - prix, co2 et duree sont des nombres positifs ou nuls
     *
     * @param champs     le tableau de champs a valider
     * @param lineNumber le numero de la ligne a valider
     * @throws DonneeInvalideException si la ligne n'est pas valide
     */
    public static void estValide(String[] champs, int lineNumber) throws DonneeInvalideException {

        if (champs.length < 6) {
            throw new DonneeInvalideException("Ligne (" + lineNumber + ") non valide : Pas assez de champs");
        }
        for (int i = 0; i < champs.length; i++) {
            if (champs[i].isEmpty()) {
                throw new DonneeInvalideException(
                        "Ligne (" + lineNumber + ") non valide : Le champs " + i + " est vide");
            }
        }
        int prix = Integer.parseInt(champs[3]);
        double co2 = Double.parseDouble(champs[4]);
        int duree = Integer.parseInt(champs[5]);
        if (prix < 0 || co2 < 0 || duree < 0) {
            throw new DonneeInvalideException("Ligne (" + lineNumber + ") non valide : L'une des données est négative");
        }

        try {

            ModaliteTransport.valueOf(champs[2]);

        } catch (IllegalArgumentException iae) {

            throw new DonneeInvalideException(
                    "Ligne (" + lineNumber + ") non valide : La modalité de transport n'existe pas");
        }

    }

    /**
     * Filtre les connexions d'une Plateforme selon la modalite choisie.
     * Retourne une nouvelle Plateforme contenant uniquement les connexions
     * correspondant a la modalite donnee.
     *
     * @param plateforme la plateforme source
     * @param modalite   la modalite a conserver
     * @return une nouvelle Plateforme filtree
     */
    public static Plateforme filtrerParModalite(Plateforme plateforme, ModaliteTransport modalite) {

        Plateforme filtre = new Plateforme();
        for (Connexion c : plateforme.getConnexions()) {
            if (!(c instanceof Arete)) {
                continue;
            }
            Arete a = (Arete) c;
            if (a.getModalite() == modalite) {
                filtre.ajouterLieu(a.getDepart());
                filtre.ajouterLieu(a.getArrivee());
                filtre.ajouterConnexion(a);
            }
        }
        return filtre;
    }

    /**
     * Parse un tableau de chaines et retourne une liste de Correspondance valides.
     * Les lignes invalides sont ignorees.
     *
     * @param data le tableau de chaines a parser
     * @return une liste de Correspondance
     * @throws DonneeInvalideException si une ligne de correspondance est invalide
     */
    public static ArrayList<Correspondance> parserCorrespondances(String[] data) throws DonneeInvalideException {
        ArrayList<Correspondance> correspondances = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            String[] champs = data[i].split(";");
            if (estValideCorrespondance(champs, i)) {

                Ville ville = new Ville(champs[0]);
                ModaliteTransport modaliteArrivee = ModaliteTransport.valueOf(champs[1].toUpperCase());
                ModaliteTransport modaliteDepart = ModaliteTransport.valueOf(champs[2].toUpperCase());
                int duree = Integer.parseInt(champs[3]);
                double co2 = Double.parseDouble(champs[4]);
                int prix = Integer.parseInt(champs[5]);
                Correspondance c = new Correspondance(ville, modaliteArrivee, modaliteDepart, duree, co2, prix);
                correspondances.add(c);
            } else {
                throw new DonneeInvalideException("Correspondances : Ligne (" + i + ") invalide.");
            }
        }
        return correspondances;
    }

    /**
     * Verifie qu'une ligne de correspondance est valide :
     * - au moins 6 champs
     * - aucun champ vide
     * - duree, co2 et prix sont positifs ou nuls
     *
     * @param champs     le tableau de champs a valider
     * @param lineNumber le numéro de ligne (pour le message d'erreur)
     * @return true si la ligne est valide
     * @throws DonneeInvalideException si la ligne est invalide
     */
    public static boolean estValideCorrespondance(String[] champs, int lineNumber) throws DonneeInvalideException {
        if (champs.length < 6)
            throw new DonneeInvalideException("Ligne (" + lineNumber + ") non valide : Pas assez de champs");
        for (int i = 0; i < 6; i++) {
            if (champs[i].isEmpty())
                throw new DonneeInvalideException(
                        "Ligne (" + lineNumber + ") non valide : Le champs " + i + " est vide");
        }
        int duree = Integer.parseInt(champs[3]);
        double co2 = Double.parseDouble(champs[4]);
        int prix = Integer.parseInt(champs[5]);
        if (duree < 0 || co2 < 0 || prix < 0)
            throw new DonneeInvalideException("Ligne (" + lineNumber + ") non valide : L'une des données est négative");

        try {

            ModaliteTransport.valueOf(champs[1]);
            ModaliteTransport.valueOf(champs[2]);

        } catch (IllegalArgumentException iae) {

            throw new DonneeInvalideException("Ligne (" + lineNumber
                    + ") non valide : L'une des modalités de transport n'existe pas (ou les deux)");
        }

        return true;
    }

    /**
     * Affiche un voyage en ne montrant que les points importants :
     * le depart, l'arrivee et les lieux ou il y a un changement de modalite.
     *
     * @param voyage le voyage a afficher
     */
    public static void afficherVoyageFiltré(Voyage voyage) {
        ArrayList<Arete> aretes = new ArrayList<>();
        for (Connexion c : voyage.aretes()) {
            if (c instanceof Arete) {
                aretes.add((Arete) c);
            }
        }
        System.out.print(aretes.get(0).getDepart().toString());
        for (int i = 0; i < aretes.size() - 1; i++) {
            Arete actuelle = aretes.get(i);
            Arete suivante = aretes.get(i + 1);
            if (actuelle.getModalite() != suivante.getModalite()) {
                System.out.print(" -> " + actuelle.getArrivee().toString());
                System.out.print(" (" + actuelle.getModalite() + "->" + suivante.getModalite() + ")");
            }
        }
        System.out.println(" -> " + aretes.get(aretes.size() - 1).getArrivee().toString());
    }
}
