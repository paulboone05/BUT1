package fr.ulille.modele;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import fr.ulille.but.sae_s2_2026.ModaliteTransport;
import fr.ulille.but.sae_s2_2026.MultiGrapheOrienteValue;

class PlateformeTest {

    private Plateforme plat;
    private Ville lille;
    private Ville paris;
    private Arete a1;
    private Correspondance corr1;

    @BeforeEach
    void initTest() {
        plat = new Plateforme();
        lille = new Ville("Lille");
        paris = new Ville("Paris");
        a1 = new Arete(lille, paris, ModaliteTransport.TRAIN, 60, 1.5, 50);
        corr1 = new Correspondance(lille, ModaliteTransport.TRAIN, ModaliteTransport.BUS, 10, 0.0, 0);
    }

    @Test
    @DisplayName("Une plateforme neuve n'a pas de lieu")
    void shouldHaveNoLieuAtStart() {
        assertEquals(0, plat.getLieux().size());
    }

    @Test
    @DisplayName("Une plateforme neuve n'a pas de connexion")
    void shouldHaveNoConnexionAtStart() {
        assertEquals(0, plat.getConnexions().size());
    }

    @Test
    @DisplayName("ajouterLieu ajoute bien un lieu")
    void shouldAddLieu() {
        plat.ajouterLieu(lille);
        assertEquals(1, plat.getLieux().size());
    }

    @Test
    @DisplayName("ajouterLieu n'ajoute pas deux fois le meme lieu")
    void shouldNotAddSameLieuTwice() {
        plat.ajouterLieu(lille);
        plat.ajouterLieu(lille);
        assertEquals(1, plat.getLieux().size());
    }

    @Test
    @DisplayName("ajouterConnexion ajoute bien une connexion")
    void shouldAddConnexion() {
        plat.ajouterConnexion(a1);
        assertEquals(1, plat.getConnexions().size());
    }

    @Test
    @DisplayName("getLieux renvoie le bon lieu apres ajout")
    void shouldGetLieuAdded() {
        plat.ajouterLieu(lille);
        assertEquals(lille, plat.getLieux().get(0));
    }

    @Test
    @DisplayName("getConnexions renvoie la bonne connexion apres ajout")
    void shouldGetConnexionAdded() {
        plat.ajouterConnexion(a1);
        assertEquals(a1, plat.getConnexions().get(0));
    }

    @Test
    @DisplayName("toString d'une plateforme vide")
    void shouldToStringEmpty() {
        assertEquals("Plateforme[0 lieux, 0 connexions, 0 correspondances]", plat.toString());
    }

    @Test
    @DisplayName("toString d'une plateforme remplie")
    void shouldToStringFilled() {
        plat.ajouterLieu(lille);
        plat.ajouterLieu(paris);
        plat.ajouterConnexion(a1);
        assertEquals("Plateforme[2 lieux, 1 connexions, 0 correspondances]", plat.toString());
    }

    @Test
    @DisplayName("Une plateforme neuve n'a pas de correspondance")
    void shouldHaveNoCorrespondanceAtStart() {
        assertEquals(0, plat.getCorrespondances().size());
    }

    @Test
    @DisplayName("ajouterCorrespondance ajoute bien une correspondance")
    void shouldAddCorrespondance() {
        plat.ajouterCorrespondance(corr1);
        assertEquals(1, plat.getCorrespondances().size());
    }

    @Test
    @DisplayName("getCorrespondances renvoie la bonne correspondance apres ajout")
    void shouldGetCorrespondanceAdded() {
        plat.ajouterCorrespondance(corr1);
        assertEquals(corr1, plat.getCorrespondances().get(0));
    }

    @Test
    @DisplayName("ajouterCorrespondance accepte plusieurs correspondances")
    void shouldAddMultipleCorrespondances() {
        Correspondance corr2 = new Correspondance(paris, ModaliteTransport.BUS, ModaliteTransport.TRAIN, 5, 0.0, 0);
        plat.ajouterCorrespondance(corr1);
        plat.ajouterCorrespondance(corr2);
        assertEquals(2, plat.getCorrespondances().size());
    }

    @Test
    @DisplayName("toString avec une correspondance")
    void shouldToStringWithCorrespondance() {
        plat.ajouterLieu(lille);
        plat.ajouterCorrespondance(corr1);
        assertEquals("Plateforme[1 lieux, 0 connexions, 1 correspondances]", plat.toString());
    }

    @Test
    public void testConstructionGraphe() {

        Plateforme p = new Plateforme();

        Ville lille = new Ville("Lille");
        Ville paris = new Ville("Paris");

        Arete a = new Arete(
                lille,
                paris,
                ModaliteTransport.TRAIN,
                66,
                0.65,
                20
        );

        p.ajouterLieu(lille);
        p.ajouterLieu(paris);
        p.ajouterConnexion(a);

        MultiGrapheOrienteValue g =
                p.construireGraphe(0.2, 0.3, 0.5);

        assertNotNull(g);
    }

    @Test
    public void testAjoutCorrespondance() {

        Plateforme p = new Plateforme();

        Ville paris = new Ville("Paris");

        Correspondance c = new Correspondance(
                paris,
                ModaliteTransport.TRAIN,
                ModaliteTransport.BUS,
                20,
                0.1,
                2
        );

        p.ajouterCorrespondance(c);

        assertEquals(1, p.getCorrespondances().size());
    }

    @Test
    public void testPoidsPrix() {

        Ville lille = new Ville("Lille");
        Ville paris = new Ville("Paris");

        Arete a = new Arete(
                lille,
                paris,
                ModaliteTransport.TRAIN,
                66,
                0.65,
                20
        );

        Plateforme p = new Plateforme();

        assertEquals(20, p.getPoids(a, TypeCout.PRIX));
    }
}
