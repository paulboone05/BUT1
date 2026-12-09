package fr.ulille.util;

import java.util.ArrayList;
import java.util.List;

import fr.ulille.but.sae_s2_2026.AlgorithmeKPCC;
import fr.ulille.but.sae_s2_2026.Chemin;
import fr.ulille.but.sae_s2_2026.Lieu;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;
import fr.ulille.comparators.ComparateurVoyage;
import fr.ulille.exception.VilleInexistanteException;
import fr.ulille.modele.Arete;
import fr.ulille.modele.Plateforme;
import fr.ulille.modele.Ville;
import fr.ulille.modele.Voyage;

/**
 * Recherche de voyages combinant les differentes modalites disponibles au
 * depart et a l'arrivee. S'appuie sur l'algorithme des k plus courts chemins
 * de la librairie, en filtrant les resultats par bornes et en eliminant les
 * voyages contenant un cycle de villes.
 *
 * @author Lucas Dubois
 * @version 1.0
 * @since 2026/05/28
 */
public class AlgorithmeKPCCEnhanced {

    private AlgorithmeKPCCEnhanced() {
    }

    /**
     * Calcule les meilleurs voyages entre deux villes en explorant toutes les
     * combinaisons de modalites de depart et d'arrivee.
     *
     * @param plateforme   la plateforme contenant les donnees du reseau
     * @param graphe       le graphe modal deja construit
     * @param villeDepart  le nom de la ville de depart
     * @param villeArrivee le nom de la ville d'arrivee
     * @param cv           le comparateur utilise pour trier les voyages
     * @param nbVoyages    le nombre maximal de voyages a renvoyer
     * @param minTemps     la duree minimale acceptee
     * @param maxTemps     la duree maximale acceptee
     * @param minCo2       les emissions minimales acceptees
     * @param maxCo2       les emissions maximales acceptees
     * @param minPrix      le prix minimal accepte
     * @param maxPrix      le prix maximal accepte
     * @return la liste des meilleurs voyages, triee et limitee a {@code nbVoyages}
     * @throws VilleInexistanteException si une des villes n'existe pas dans le
     *                                   reseau
     */
    public static List<Voyage> kpccEnhanced(Plateforme plateforme, MultiGrapheOrienteValue graphe, String villeDepart,
            String villeArrivee, ComparateurVoyage cv, int nbVoyages, double minTemps, double maxTemps, double minCo2,
            double maxCo2, double minPrix, double maxPrix) throws VilleInexistanteException {

        List<Voyage> resultats = new ArrayList<>();

        Ville depart = plateforme.trouverVille(villeDepart);
        Ville arrivee = plateforme.trouverVille(villeArrivee);

        List<ModaliteTransport> modDepart = plateforme.getModaliteParVille().get(villeDepart);
        List<ModaliteTransport> modArrivee = plateforme.getModaliteParVille().get(villeArrivee);

        for (ModaliteTransport mdlD : modDepart) {

            Ville lieuDepart = Plateforme.trouverSommet(graphe, villeDepart + "-" + mdlD);
            if (lieuDepart == null)
                continue;

            for (ModaliteTransport mdlA : modArrivee) {

                Ville lieuArrivee = Plateforme.trouverSommet(graphe, villeArrivee + "-" + mdlA);
                if (lieuArrivee == null)
                    continue;

                for (Chemin c : AlgorithmeKPCC.kpcc(graphe, lieuDepart, lieuArrivee, 20)) {
                    Voyage v = new Voyage(c.aretes());

                    if (!v.respecteBornes(minTemps, maxTemps, minCo2, maxCo2, minPrix, maxPrix)) {
                        continue;
                    }

                    ArrayList<Arete> aretes = new ArrayList<>(v.getAretes());
                    if (aretes.isEmpty())
                        continue;

                    Arete premiere = aretes.get(0);
                    String departPremiereBase = ((Ville) premiere.getDepart()).getName().split("-")[0];
                    String arriveePremiereBase = ((Ville) premiere.getArrivee()).getName().split("-")[0];
                    if (departPremiereBase.equals(arriveePremiereBase))
                        continue;

                    Arete derniere = aretes.get(aretes.size() - 1);
                    String departDerniereBase = ((Ville) derniere.getDepart()).getName().split("-")[0];
                    String arriveeDerniereBase = ((Ville) derniere.getArrivee()).getName().split("-")[0];
                    if (departDerniereBase.equals(arriveeDerniereBase))
                        continue;

                    boolean contientCycle = false;
                    List<String> sommetsVus = new ArrayList<>();

                    for (int i = 1; i < aretes.size(); i++) {
                        Lieu lieuDep = aretes.get(i).getDepart();
                        if (!(lieuDep instanceof Ville))
                            continue;

                        String sommet = ((Ville) lieuDep).getName();
                        if (sommetsVus.contains(sommet)) {
                            contientCycle = true;
                            break;
                        }
                        sommetsVus.add(sommet);
                    }

                    if (contientCycle)
                        continue;

                    boolean correspondanceDouble = false;
                    for (int i = 0; i < aretes.size() - 1; i++) {
                        Arete a1 = aretes.get(i);
                        Arete a2 = aretes.get(i + 1);

                        String villeArrivee1 = ((Ville) a1.getArrivee()).getName().split("-")[0];
                        String villeDepart2 = ((Ville) a2.getDepart()).getName().split("-")[0];
                        String villeArrivee2 = ((Ville) a2.getArrivee()).getName().split("-")[0];

                        if (villeArrivee1.equals(villeDepart2) && villeDepart2.equals(villeArrivee2) && i > 0
                                && ((Ville) aretes.get(i - 1).getArrivee()).getName().split("-")[0]
                                        .equals(villeArrivee1)) {
                            correspondanceDouble = true;
                            break;
                        }
                    }
                    if (correspondanceDouble)
                        continue;

                    boolean dejaPresent = false;
                    String sequence = v.toString();
                    for (Voyage existant : resultats) {
                        if (existant.toString().equals(sequence)) {
                            dejaPresent = true;
                            break;
                        }
                    }
                    if (!dejaPresent)
                        resultats.add(v);
                }
            }

        }

        resultats.sort(cv);
        List<Voyage> meilleurs = resultats;
        if (resultats.size() >= nbVoyages) {
            meilleurs = resultats.subList(0, nbVoyages);
        }
        return meilleurs;
    }

}