package fr.ulille;

/**
 * Lanceur unique de l'application. Selon le premier argument fourni, demarre
 * soit la version console (POO) soit la version graphique (IHM).
 *
 * <p>Utilisation :
 * <ul>
 *   <li>{@code java -jar F2-1.0.jar POO} lance la version console</li>
 *   <li>{@code java -jar F2-1.0.jar IHM} lance la version graphique</li>
 * </ul>
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class Launcher {

    private static final String MODE_POO = "POO";
    private static final String MODE_IHM = "IHM";

    private Launcher() {
    }

    /**
     * Point d'entree. Lit le premier argument et delegue au lanceur correspondant.
     * En cas d'argument invalide ou manquant, affiche un message d'aide et sort
     * avec un code d'erreur.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        if (args == null || args.length < 1) {
            afficherAide();
            System.exit(1);
        }

        String mode = args[0].trim().toUpperCase();
        String[] reste = new String[args.length - 1];
        System.arraycopy(args, 1, reste, 0, args.length - 1);

        try {
            if (mode.equals(MODE_POO)) {
                App.main(reste);
            } else if (mode.equals(MODE_IHM)) {
                LauncherJFX.main(reste);
            } else {
                System.out.println("Mode inconnu : " + args[0]);
                afficherAide();
                System.exit(2);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du lancement de l'application : " + e.getMessage());
            e.printStackTrace();
            System.exit(3);
        }
    }

    /**
     * Affiche le mode d'emploi du lanceur sur la sortie standard.
     */
    private static void afficherAide() {
        System.out.println("Usage : java -jar F2-1.0.jar [POO|IHM]");
        System.out.println("  POO : lance la version console");
        System.out.println("  IHM : lance la version graphique JavaFX");
    }
}
