package fr.ulille.view;

import java.util.List;

import javafx.scene.image.Image;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.modele.Arete;
import fr.ulille.modele.TypeCout;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Fabrique de {@link TrajetData} à partir d'un {@link Voyage}. Utilisée
 * notamment au chargement pour reconstruire les cartes des favoris et de
 * l'historique désérialisés.
 *
 * @author Mathias Thiebaut
 * @version 1.0
 */
public class TrajetDataFactory {

    private final Image imgTrain;
    private final Image imgPlane;
    private final Image imgBus;

    /** Construit la fabrique et précharge les icônes de modalités. */
    public TrajetDataFactory() {
        this.imgTrain = loadIcon("train.png");
        this.imgPlane = loadIcon("avion.png");
        this.imgBus = loadIcon("autobus.png");
    }

    private Image loadIcon(String name) {
        return new Image(getClass().getResourceAsStream("/fr/ulille/icons/" + name));
    }

    /**
     * Construit un {@link TrajetData} à partir d'un voyage.
     *
     * @param voyage    le voyage source
     * @param minCo2Val CO2 minimum du contexte (favoris ou historique)
     * @return les données prêtes pour la vue
     */
    public TrajetData build(Voyage voyage, double minCo2Val) {
        List<Arete> aretes = voyage.getAretes();

        String[] villesArr = new String[aretes.size() + 1];
        villesArr[0] = ((Ville) aretes.get(0).getDepart()).getName();
        for (int i = 0; i < aretes.size(); i++) {
            villesArr[i + 1] = ((Ville) aretes.get(i).getArrivee()).getName();
        }

        Image[] modesArr = new Image[aretes.size()];
        for (int i = 0; i < aretes.size(); i++) {
            modesArr[i] = getIconeMode(aretes.get(i).getModalite());
        }

        Image mainModeImg = getIconeMode(aretes.get(0).getModalite());
        // Tolérance de 0.01 pour éviter les égalités flottantes.
        boolean eco = voyage.coutTotal(TypeCout.CO2) <= minCo2Val + 0.01;
        String prix = String.valueOf((int) voyage.coutTotal(TypeCout.PRIX));
        String co2 = String.format("%.2f kg", voyage.coutTotal(TypeCout.CO2));
        String duree = (int) voyage.coutTotal(TypeCout.TEMPS) + " min";

        return new TrajetData(mainModeImg, prix, null, co2, duree, villesArr, modesArr, eco, voyage);
    }

    /** @return l'icône associée à la modalité (train par défaut) */
    private Image getIconeMode(ModaliteTransport mode) {
        if (mode == ModaliteTransport.TRAIN)
            return imgTrain;
        if (mode == ModaliteTransport.AVION)
            return imgPlane;
        if (mode == ModaliteTransport.BUS)
            return imgBus;
        return imgTrain;
    }
}
