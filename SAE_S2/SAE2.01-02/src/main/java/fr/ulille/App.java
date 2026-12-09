package fr.ulille;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;
import fr.ulille.comparators.ComparateurVoyage;
import fr.ulille.exception.DonneeInvalideException;
import fr.ulille.exception.VilleInexistanteException;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Plateforme;
import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;
import fr.ulille.modele.Voyageur;
import fr.ulille.util.AlgorithmeKPCCEnhanced;
import fr.ulille.util.CSVReader;
import fr.ulille.util.DataParser;
import fr.ulille.util.Normalisation;
import fr.ulille.but.sae_s2_2026.Lieu;

/**
 * Version console de l'application : saisie des préférences au clavier puis affichage des meilleurs voyages trouvés.
 *
 * @author Lucas Dubois
 * @version 2.0
 */
public class App {

    /** Poids du critère le plus important choisi par l'utilisateur. */
    public static final double POIDS_PRINCIPAL = 0.5;
    /** Poids du critère intermédiaire. */
    public static final double POIDS_SECONDAIRE = 0.3;
    /** Poids du critère le moins important. */
    public static final double POIDS_TERTIAIRE = 0.2;

    /** Classe utilitaire : pas d'instanciation. */
    private App() {
    }

    /**
     * Point d'entrée de la version console.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {

        String[] data_reseau = null;
        String[] data_corres = null;

        // Lecture des CSV
        try {
            data_reseau = CSVReader.read("/fr/ulille/data/reseau.csv");
            data_corres = CSVReader.read("/fr/ulille/data/correspondances.csv");
        } catch (FileNotFoundException fnfe) {
            System.out.println("Erreur : fichier introuvable : " + fnfe.getMessage());
            System.exit(1);
        } catch (IOException ioe) {
            System.out.println("Erreur de lecture : " + ioe.getMessage());
            System.exit(1);
        }

        // Construction de la plateforme
        Plateforme plateforme = null;
        try {
            plateforme = DataParser.parserDonnees(data_reseau);
            plateforme.setCorrespondances(DataParser.parserCorrespondances(data_corres));
        } catch (DonneeInvalideException die) {
            System.out.println("Erreur dans les donnees : " + die.getMessage());
            System.exit(2);
        }

        ArrayList<String> villesDispo = listerVilles(plateforme);

        Scanner sc = new Scanner(System.in);

        System.out.println("=== Comparateur d'itineraires ===");
        System.out.print("Votre nom : ");
        String nom = sc.nextLine().trim();
        if (nom.isEmpty()) {
            nom = "Voyageur";
        }

        afficherVillesDispo(villesDispo);

        String villeDepart = lireVilleValide(sc, "Ville de depart : ", villesDispo, null);
        String villeArrivee = lireVilleValide(sc, "Ville d'arrivee : ", villesDispo, villeDepart);

        // On demande l'ordre des critères
        System.out.println("\nChoisissez l'ORDRE d'importance des criteres :");
        System.out.println("  1 - Temps");
        System.out.println("  2 - CO2");
        System.out.println("  3 - Prix");
        System.out.println("(le 1er critere pesera " + POIDS_PRINCIPAL
                + ", le 2e " + POIDS_SECONDAIRE + ", le 3e " + POIDS_TERTIAIRE + ")");

        int premier = lireCritere(sc, "Critere le plus important (1, 2 ou 3) : ", -1, -1);
        int second = lireCritere(sc, "Critere intermediaire (1, 2 ou 3) : ", premier, -1);
        int troisieme = troisiemeCritere(premier, second);
        System.out.println("Critere le moins important : " + nomCritere(troisieme));

        double[] poids = poidsSelonOrdre(premier, second, troisieme);
        double poidsTemps = poids[0];
        double poidsCo2 = poids[1];
        double poidsPrix = poids[2];

        Voyageur voyageur = null;
        try {
            voyageur = new Voyageur(nom, poidsTemps, poidsCo2, poidsPrix);
        } catch (IllegalArgumentException iae) {
            // normalement ça arrive jamais vu qu'on contrôle l'ordre, mais le Voyageur vérifie quand même donc on catch au cas où
            System.out.println("Erreur : " + iae.getMessage());
            sc.close();
            System.exit(3);
        }

        System.out.println("\nBornes maximales (laissez vide pour aucune limite).");
        double maxTemps = lireBorneMax(sc, "Duree max (minutes) : ");
        double maxCo2 = lireBorneMax(sc, "CO2 max (kg) : ");
        double maxPrix = lireBorneMax(sc, "Prix max (euros) : ");

        sc.close();

        MultiGrapheOrienteValue graph = plateforme.construireGraphe(poidsTemps, poidsCo2, poidsPrix);

        System.out.println("\nBonjour " + voyageur.getNom() + ", recherche en cours...\n");

        List<Voyage> resultats = null;
        try {
            resultats = AlgorithmeKPCCEnhanced.kpccEnhanced(
                    plateforme, graph, villeDepart, villeArrivee,
                    new ComparateurVoyage(poidsTemps, poidsCo2, poidsPrix),
                    5, 0, maxTemps, 0, maxCo2, 0, maxPrix);
        } catch (VilleInexistanteException vie) {
            // ne devrait pas arriver vu qu'on vérifie déjà les villes
            System.out.println("Erreur : " + vie.getMessage());
            System.exit(4);
        }

        afficherVoyages(resultats, voyageur);
    }

    /**
     * Liste des noms de villes de la plateforme, triés et sans doublon.
     *
     * @param plateforme la plateforme chargée
     * @return les noms des villes
     */
    public static ArrayList<String> listerVilles(Plateforme plateforme) {
        ArrayList<String> noms = new ArrayList<>();
        for (Lieu l : plateforme.getLieux()) {
            if (l instanceof Ville) {
                String nom = ((Ville) l).getName();
                if (!noms.contains(nom)) {
                    noms.add(nom);
                }
            }
        }
        java.util.Collections.sort(noms);
        return noms;
    }

    /**
     * Affiche les villes disponibles sur 3 colonnes.
     *
     * @param villes les noms à afficher
     */
    public static void afficherVillesDispo(ArrayList<String> villes) {
        System.out.println("\nVilles disponibles :");
        for (int i = 0; i < villes.size(); i++) {
            System.out.print("  - " + villes.get(i));
            if ((i + 1) % 3 == 0) {
                System.out.println();
            }
        }
        //si le nombre de villes n'est pas multiple de 3
        if (villes.size() % 3 != 0) {
            System.out.println();
        }
        System.out.println();
    }

    /**
     * Lit une ville au clavier en redemandant tant qu'elle n'est pas valide.
     * Les accents sont ignorés via {@link Normalisation#sansAccent(String)}.
     *
     * @param sc          le scanner
     * @param message     l'invite à afficher
     * @param villesDispo les villes acceptées
     * @param interdite   ville à refuser (peut être null)
     * @return le nom officiel de la ville saisie
     */
    public static String lireVilleValide(Scanner sc, String message,
                                         ArrayList<String> villesDispo, String interdite) {
        while (true) {
            System.out.print(message);
            String saisie = sc.nextLine().trim();
            if (saisie.isEmpty()) {
                System.out.println("Le nom de la ville ne peut pas etre vide.");
                continue;
            }
            // on enlève les accents pour faire les comparaisons
            String saisieNormalisee = Normalisation.sansAccent(saisie);
            String trouvee = null;
            for (String v : villesDispo) {
                if (v.equalsIgnoreCase(saisieNormalisee)) {
                    trouvee = v;
                    break;
                }
            }
            if (trouvee == null) {
                System.out.println("Ville inconnue. Choisissez parmi la liste affichee.");
                continue;
            }
            if (interdite != null && trouvee.equalsIgnoreCase(interdite)) {
                System.out.println("Cette ville est deja celle de depart, choisissez-en une autre.");
                continue;
            }
            return trouvee;
        }
    }

    /**
     * Lit un numéro de critère (1, 2 ou 3) en refusant les doublons.
     *
     * @param sc      le scanner
     * @param message l'invite
     * @param exclu1  numéro déjà choisi (-1 si aucun)
     * @param exclu2  autre numéro déjà choisi (-1 si aucun)
     * @return le numéro saisi
     */
    public static int lireCritere(Scanner sc, String message, int exclu1, int exclu2) {
        while (true) {
            System.out.print(message);
            String ligne = sc.nextLine().trim();
            try {
                int n = Integer.parseInt(ligne);
                if (n < 1 || n > 3) {
                    System.out.println("Veuillez entrer 1, 2 ou 3.");
                } else if (n == exclu1 || n == exclu2) {
                    System.out.println("Ce critere a deja ete choisi.");
                } else {
                    return n;
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Veuillez entrer un nombre valide.");
            }
        }
    }

    /**
     * Renvoie le numéro de critère restant parmi {1, 2, 3} quand deux ont
     * déjà été choisis.
     *
     * @param a premier critère pris
     * @param b second critère pris
     * @return le critère restant
     */
    public static int troisiemeCritere(int a, int b) {
        int restant = 0;
        for (int n = 1; n <= 3; n++) {
            if (n != a && n != b) {
                restant = n;
            }
        }
        return restant;
    }

    /**
     * Renvoie le libellé d'un critère.
     *
     * @param n 1, 2 ou 3
     * @return "Temps", "CO2" ou "Prix"
     */
    public static String nomCritere(int n) {
        String nom = "";
        if (n == 1) nom = "Temps";
        else if (n == 2) nom = "CO2";
        else if (n == 3) nom = "Prix";
        return nom;
    }

    /**
     * Calcule les poids (Temps, CO2, Prix) selon l'ordre d'importance donné.
     *
     * @param premier   critère prioritaire
     * @param second    critère intermédiaire
     * @param troisieme critère le moins important
     * @return tableau {poidsTemps, poidsCo2, poidsPrix}
     */
    public static double[] poidsSelonOrdre(int premier, int second, int troisieme) {
        double[] poids = new double[3];
        poids[premier - 1] = POIDS_PRINCIPAL;
        poids[second - 1] = POIDS_SECONDAIRE;
        poids[troisieme - 1] = POIDS_TERTIAIRE;
        return poids;
    }

    /**
     * Lit une borne maximale. Renvoie {@link Double#MAX_VALUE} si la saisie
     * est vide (pas de limite).
     *
     * @param sc      le scanner
     * @param message l'invite
     * @return la borne saisie
     */
    public static double lireBorneMax(Scanner sc, String message) {
        while (true) {
            System.out.print(message);
            String ligne = sc.nextLine().trim();
            if (ligne.isEmpty()) {
                return Double.MAX_VALUE;
            }
            try {
                //remplace la virgule par un point
                double valeur = Double.parseDouble(ligne.replace(',', '.'));
                if (valeur < 0) {
                    System.out.println("La borne doit etre positive.");
                } else {
                    return valeur;
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Veuillez entrer un nombre valide.");
            }
        }
    }

    /**
     * Affiche la liste de voyages dans la console.
     *
     * @param voyages  les voyages à afficher
     * @param voyageur le voyageur (pour rappeler ses poids)
     */
    public static void afficherVoyages(List<Voyage> voyages, Voyageur voyageur) {
        if (voyages == null || voyages.isEmpty()) {
            System.out.println("Aucun voyage disponible.");
            return;
        }

        System.out.println(voyages.size() + " voyage(s) trouve(s).");
        System.out.println("=== Tries selon vos preferences (Temps: "
                + voyageur.getPoidsTemps() + " | CO2: " + voyageur.getPoidsCo2()
                + " | Prix: " + voyageur.getPoidsPrix() + ") ===\n");

        for (int i = 0; i < voyages.size(); i++) {
            Voyage v = voyages.get(i);
            System.out.println("Voyage " + (i + 1) + " : " + cheminFiltre(v));
            System.out.println("    Duree : " + (int) v.coutTotal(TypeCout.TEMPS) + " min"
                    + " | CO2 : " + String.format("%.2f", v.coutTotal(TypeCout.CO2)) + " kg"
                    + " | Prix : " + (int) v.coutTotal(TypeCout.PRIX) + " euros");
            System.out.println();
        }
    }

    /**
     * Représentation textuelle d'un voyage limitée aux points d'intérêt :
     * départ, arrivée et villes où la modalité change.
     *
     * @param v le voyage
     * @return la chaîne formatée
     */
    public static String cheminFiltre(Voyage v) {
        List<Arete> aretes = v.getAretes();
        if (aretes.isEmpty()) {
            return "(vide)";
        }

        ArrayList<String> villes = new ArrayList<>();
        ArrayList<String> modes = new ArrayList<>();

        // on démarre avec la ville de départ et la 1ère modalité
        villes.add(nomVille(aretes.get(0).getDepart()));
        modes.add(aretes.get(0).getModalite().toString());

        // on parcourt et on n'ajoute une ville que quand la modalité change
        for (int i = 1; i < aretes.size(); i++) {
            Arete a = aretes.get(i);
            String modePrecedent = aretes.get(i - 1).getModalite().toString();
            String modeCourant = a.getModalite().toString();
            if (!modePrecedent.equals(modeCourant)) {
                villes.add(nomVille(a.getDepart()));
                modes.add(modeCourant);
            }
        }

        // et on ajoute l'arrivée a la fin
        villes.add(nomVille(aretes.get(aretes.size() - 1).getArrivee()));

        String resultat = villes.get(0);
        for (int i = 1; i < villes.size(); i++) {
            resultat += " --[" + modes.get(i - 1) + "]--> " + villes.get(i);
        }
        return resultat;
    }

    /**
     * Enlève le suffixe de modalité ("-TRAIN", "-AVION", "-BUS") du nom d'un
     * sommet du graphe.
     *
     * @param lieu un sommet (typiquement une Ville)
     * @return le nom de la ville sans suffixe
     */
    public static String nomVille(Lieu lieu) {
        String nom = ((Ville) lieu).getName();
        if (nom.endsWith("-TRAIN")) {
            nom = nom.substring(0, nom.length() - 6);
        } else if (nom.endsWith("-AVION")) {
            nom = nom.substring(0, nom.length() - 6);
        } else if (nom.endsWith("-BUS")) {
            nom = nom.substring(0, nom.length() - 4);
        }
        return nom;
    }
}
