package fr.ulille;

/**
 * Lanceur de l'application JavaFX : regle les proprietes de rendu selon l'OS
 * puis lance {@link AppJFX}.
 *
 * @author Lucas Dubois
 * @version 1.1
 */
public class LauncherJFX {

    /** Classe de lancement. */
    private LauncherJFX() {
    }

    /**
     * Lance l'application graphique.
     *
     * @param args arguments transmis à {@link AppJFX#main(String[])}
     */
    public static void main(String[] args) {
        String os = System.getProperty("os.name", "").toLowerCase();

        // d3d n'existe que sous Windows ; ailleurs on laisse JavaFX choisir.
        if (os.contains("win")) {
            System.setProperty("prism.order", "d3d");
        }

        System.setProperty("prism.allowhidpi", "false");
        System.setProperty("webview.graphics", "false");

        AppJFX.main(args);
    }
}
