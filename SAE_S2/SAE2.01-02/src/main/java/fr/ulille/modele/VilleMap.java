package fr.ulille.modele;

/**
 * Représente une ville géolocalisée par sa latitude et sa longitude, utilisée
 * pour positionner les marqueurs sur la carte.
 */
public class VilleMap {

    /** Nom de la ville. */
    private final String name;
    /** Latitude de la ville. */
    private final double lat;
    /** Longitude de la ville. */
    private final double lon;

    /**
     * Construit une ville géolocalisée.
     *
     * @param name le nom de la ville
     * @param lat  la latitude
     * @param lon  la longitude
     */
    public VilleMap(String name, double lat, double lon) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }

    /**
     * Renvoie le nom de la ville.
     *
     * @return le nom de la ville
     */
    public String getName() {
        return name;
    }

    /**
     * Renvoie la latitude de la ville.
     *
     * @return la latitude de la ville
     */
    public double getLat() {
        return lat;
    }

    /**
     * Renvoie la longitude de la ville.
     *
     * @return la longitude de la ville
     */
    public double getLon() {
        return lon;
    }
}