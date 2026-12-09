package fr.ulille.exception;

/**
 * Exception levee lorsqu'une ville demandee n'existe pas dans le reseau.
 *
 * @author Lucas Dubois
 * @version 1.0
 * @since 2026/05/08
 */
public class VilleInexistanteException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cree l'exception avec un message decrivant la ville introuvable.
     *
     * @param msg le message d'erreur
     */
    public VilleInexistanteException(String msg) {
        super(msg);
    }

    /**
     * Cree l'exception sans message.
     */
    public VilleInexistanteException() {
        super();
    }

}
