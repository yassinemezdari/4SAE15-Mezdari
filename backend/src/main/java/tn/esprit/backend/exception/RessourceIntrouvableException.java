package tn.esprit.backend.exception;

public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String type, Long id) {
        super(type + " introuvable (id = " + id + ")");
    }
}
