package fr.ulille.view;

import javafx.scene.Parent;
import javafx.scene.layout.VBox;

/**
 * Classe de base des panneaux flottants (préférences, résultats, détail,
 * historique).
 *
 * @author Lucas Dubois
 * @version 1.0
 */
public abstract class PanelView extends VBox {

    /**
     * Construit le panneau avec l'espacement vertical donné.
     *
     * @param n espacement vertical (passé à {@link VBox})
     */
    public PanelView(int n) {
        super(n);
    }

    /**
     * Renvoie la racine JavaFX du panneau.
     *
     * @return la racine JavaFX à insérer dans la scène
     */
    public abstract Parent getRoot();

    /**
     * Hook appelé par {@link MainView} lorsque le filtre par mode de transport
     * change. Par défaut ne fait rien.
     */
    public void refreshFilter() {
    }

}
