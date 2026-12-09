package fr.ulille.modele;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.ulille.but.sae_s2_2026.Connexion;
import fr.ulille.but.sae_s2_2026.Lieu;
import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;
import fr.ulille.exception.VilleInexistanteException;

/**
 * Une plateforme qui contient les lieux, les connexions et les correspondances
 * du reseau.
 * <p>
 * Sert a construire le graphe pour trouver les meilleurs voyages.
 * Depuis la version 2, elle stocke aussi les correspondances entre modalites.
 * </p>
 *
 * @author Mathias Thiebaut &amp; Lucas Dubois
 * @version 2.0
 * @since 2026/04/23
 */
public class Plateforme {

    private List<Lieu> lieux;
    private List<Connexion> connexions;
    private List<Correspondance> correspondances;
    private Map<String, List<ModaliteTransport>> modalitesParVille;

    /**
     * Cree une plateforme vide.
     */
    public Plateforme() {
        this.lieux = new ArrayList<Lieu>();
        this.connexions = new ArrayList<Connexion>();
        this.correspondances = new ArrayList<Correspondance>();
    }

    /**
     * Ajoute un lieu si il n'est pas deja present.
     *
     * @param l le lieu a ajouter
     */
    public void ajouterLieu(Lieu l) {
        if (!this.lieux.contains(l)) {
            this.lieux.add(l);
        }
    }

    /**
     * Ajoute une connexion a la plateforme.
     *
     * @param c la connexion a ajouter
     */
    public void ajouterConnexion(Connexion c) {
        this.connexions.add(c);
    }

    /**
     * Renvoie la liste des lieux de la plateforme.
     *
     * @return la liste des lieux
     */
    public List<Lieu> getLieux() {
        return this.lieux;
    }

    /**
     * Renvoie la liste des connexions de la plateforme.
     *
     * @return la liste des connexions
     */
    public List<Connexion> getConnexions() {
        return this.connexions;
    }

    /**
     * Ajoute une correspondance a la plateforme.
     *
     * @param c la correspondance a ajouter
     */
    public void ajouterCorrespondance(Correspondance c) {
        this.correspondances.add(c);
    }

    /**
     * Redéfinis les correspondances de la plateforme.
     *
     * @param l La nouvelle liste de correspondances.
     */
    public void setCorrespondances(List<Correspondance> l) {
        this.correspondances = List.copyOf(l);
    }

    /**
     * Renvoie la liste des correspondances de la plateforme.
     *
     * @return la liste des correspondances
     */
    public List<Correspondance> getCorrespondances() {
        return this.correspondances;
    }

    /**
     * Renvoie une chaine qui decrit la plateforme (nombre de lieux, connexions et
     * correspondances).
     *
     * @return la chaine de description
     */
    @Override
    public String toString() {
        return "Plateforme[" + this.lieux.size() + " lieux, " + this.connexions.size() + " connexions, "
                + this.correspondances.size() + " correspondances]";
    }

    /**
     * Construit un graphe oriente value a partir des connexions et des
     * correspondances de la plateforme.
     * <p>
     * Chaque arete recoit un poids combinant les trois criteres de cout
     * (temps, CO2, prix) ponderes par les coefficients fournis.
     * </p>
     *
     * @param poidsTemps le poids accorde a la duree
     * @param poidsCo2   le poids accorde aux emissions de CO2
     * @param poidsPrix  le poids accorde au prix
     * @return le graphe construit avec les sommets et aretes de la plateforme
     *
     * @since 2026/05/28
     */
    public MultiGrapheOrienteValue construireGraphe(double poidsTemps, double poidsCo2, double poidsPrix) {

        MultiGrapheOrienteValue graph = new MultiGrapheOrienteValue();

        // Connexions classiques

        for (Connexion c : this.connexions) {

            if (!(c instanceof Arete)) {
                continue;
            }
            Arete a = (Arete) c;
            Lieu depart = a.getDepart();
            Lieu arrivee = a.getArrivee();
            if (!(depart instanceof Ville) || !(arrivee instanceof Ville)) {
                continue;
            }
            Ville sommetDep = new Ville(((Ville) depart).getName() + "-" + a.getModalite());
            Ville sommetArr = new Ville(((Ville) arrivee).getName() + "-" + a.getModalite());

            graph.ajouterSommet(sommetDep);
            graph.ajouterSommet(sommetArr);

            Arete areteModale = new Arete(sommetDep, sommetArr, a.getModalite(), a.getDuree(), a.getCo2(),
                    a.getPrice());
            double poids = (poidsTemps * a.getDuree())
                    + (poidsCo2 * a.getCo2())
                    + (poidsPrix * a.getPrice());
            graph.ajouterArete(areteModale, poids);
        }

        // Correspondances

        for (Correspondance cor : this.correspondances) {

            Ville sommetDe = new Ville(cor.getVilleNom() + "-" + cor.getModaliteDepart());
            Ville sommetVers = new Ville(cor.getVilleNom() + "-" + cor.getModaliteArrivee());
            graph.ajouterSommet(sommetDe);
            graph.ajouterSommet(sommetVers);

            Arete ac = new Arete(sommetDe, sommetVers, cor.getModaliteArrivee(), cor.getDuree(), cor.getCo2(),
                    cor.getPrix());

            double poids = (poidsTemps * ac.getDuree())
                    + (poidsCo2 * ac.getCo2())
                    + (poidsPrix * ac.getPrice());
            graph.ajouterArete(ac, poids);
        }

        // Gestion des différentes modalités disponibles sur une seule ville

        modalitesParVille = new HashMap<>();

        for (Connexion c : this.connexions) {

            Lieu depart = c.getDepart();
            Lieu arrivee = c.getArrivee();
            if (!(depart instanceof Ville) || !(arrivee instanceof Ville)) {
                continue;
            }
            String nomDep = ((Ville) depart).getName();
            String nomArr = ((Ville) arrivee).getName();
            ModaliteTransport mod = c.getModalite();
            modalitesParVille.computeIfAbsent(nomDep, k -> new ArrayList<>());
            if (!modalitesParVille.get(nomDep).contains(mod)) {
                modalitesParVille.get(nomDep).add(mod);
            }
            modalitesParVille.computeIfAbsent(nomArr, k -> new ArrayList<>());
            if (!modalitesParVille.get(nomArr).contains(mod)) {
                modalitesParVille.get(nomArr).add(mod);
            }
        }

        for (Correspondance cor : this.correspondances) {
            String nomVille = cor.getVilleNom();
            modalitesParVille.computeIfAbsent(nomVille, k -> new ArrayList<>());
            if (!modalitesParVille.get(nomVille).contains(cor.getModaliteDepart())) {
                modalitesParVille.get(nomVille).add(cor.getModaliteDepart());
            }
            if (!modalitesParVille.get(nomVille).contains(cor.getModaliteArrivee())) {
                modalitesParVille.get(nomVille).add(cor.getModaliteArrivee());
            }
        }

        return graph;
    }

    /**
     * Recherche et renvoie la ville dont le nom correspond a celui fourni.
     *
     * @param nom le nom de la ville a rechercher
     * @return la {@link Ville} correspondante
     * @throws VilleInexistanteException si aucune ville avec ce nom n'est trouvee
     *
     * @since 2026/05/28
     */
    public Ville trouverVille(String nom) throws VilleInexistanteException {

        for (Lieu l : this.getLieux()) {
            if (l instanceof Ville) {
                Ville v = (Ville) l;
                if (v.getName().equals(nom))
                    return v;
            }
        }
        throw new VilleInexistanteException("Ville non trouvée : " + nom);
    }

    /**
     * Renvoie le cout d'une connexion selon le critere demande.
     * Vaut 1.0 par defaut si la connexion n'est pas une {@link Arete}.
     *
     * @param c       la connexion concernee
     * @param critere le critere de cout ({@link TypeCout#CO2},
     *                {@link TypeCout#PRIX} ou {@link TypeCout#TEMPS})
     * @return le cout de la connexion pour ce critere
     */
    public double getPoids(Connexion c, TypeCout critere) {
        double poids = 1.0;
        if (c instanceof Arete) {
            Arete a = (Arete) c;
            switch (critere) {
                case CO2:
                    poids = a.getCo2();
                    break;
                case PRIX:
                    poids = a.getPrice();
                    break;
                case TEMPS:
                    poids = a.getDuree();
                    break;
            }
        }
        return poids;
    }

    /**
     * Renvoie le cout d'une correspondance selon le critere demande.
     *
     * @param c       la correspondance concernee
     * @param critere le critere de cout ({@link TypeCout#CO2},
     *                {@link TypeCout#PRIX} ou {@link TypeCout#TEMPS})
     * @return le cout de la correspondance pour ce critere
     */
    public double getPoids(Correspondance c, TypeCout critere) {
        double poids = 1.0;

        switch (critere) {
            case CO2:
                poids = c.getCo2();
                break;
            case PRIX:
                poids = c.getPrix();
                break;
            case TEMPS:
                poids = c.getDuree();
                break;

        }
        return poids;
    }

    /**
     * Renvoie les modalites de transport disponibles pour chaque ville,
     * calculees lors du dernier appel a
     * {@link #construireGraphe(double, double, double)}.
     *
     * @return la table associant chaque nom de ville a ses modalites
     */
    public Map<String, List<ModaliteTransport>> getModaliteParVille() {
        return this.modalitesParVille;
    }

    /**
     * Recherche un sommet (ville modale) du graphe par son nom.
     *
     * @param graphe le graphe dans lequel chercher
     * @param nom    le nom complet du sommet recherche (ex. "Lille-TRAIN")
     * @return la {@link Ville} correspondante, ou {@code null} si aucune ne
     *         correspond
     */
    public static Ville trouverSommet(MultiGrapheOrienteValue graphe, String nom) {
        Ville trouvee = null;
        for (Lieu l : graphe.sommets()) {
            if (l instanceof Ville) {
                Ville v = (Ville) l;
                if (v.getName().equals(nom)) {
                    trouvee = v;
                }
            }
        }
        return trouvee;
    }

}
