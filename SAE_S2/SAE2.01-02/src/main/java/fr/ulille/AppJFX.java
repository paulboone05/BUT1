package fr.ulille;

import fr.ulille.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entree de l'application graphique JavaFX : construit la fenetre
 * principale, charge la feuille de style et affiche la vue principale.
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public class AppJFX extends Application {

    /** Constructeur par défaut requis par JavaFX. */
    public AppJFX() {
    }

    @Override
    public void start(Stage stage) {

        try {

            MainView mainView = new MainView();

            Scene scene = new Scene(mainView.getRoot(), 1920, 1080);

            String css = getClass()
                    .getResource("/fr/ulille/styles/panels.css")
                    .toExternalForm();

            scene.getStylesheets().add(css);

            stage.setTitle("MPL Maps");
            stage.setScene(scene);
            // Empêche de rétrécir la fenêtre sous la taille du plus grand
            // panneau (Statistiques : 1100x760, panneaux latéraux : 434x879),
            // en tenant compte des ancrages (top:20, left:50, bottom:20) et
            // d'une marge pour les décorations de la fenêtre.
            stage.setMinWidth(1200);
            stage.setMinHeight(960);
            stage.show();

        } catch (Throwable t) {
            t.printStackTrace();
        }

    }

    /**
     * Point d'entrée de l'application graphique.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            System.err.println("THREAD = " + t);
            e.printStackTrace();
        });
        launch();
    }
}
