package fr.ulille.exception;

/**
 * Exception levee lorsqu'une donnee lue (ligne de CSV, champ) ne respecte pas
 * le format attendu ou contient une valeur invalide.
 *
 * @author Lucas Dubois
 * @version 1.0
 * @since 2026/05/08
 */
public class DonneeInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cree l'exception avec un message decrivant la donnee invalide.
     *
     * @param msg le message d'erreur
     */
    public DonneeInvalideException(String msg) {
        super(msg);
    }

    /**
     * Cree l'exception sans message.
     */
    public DonneeInvalideException() {
        super();
    }

}