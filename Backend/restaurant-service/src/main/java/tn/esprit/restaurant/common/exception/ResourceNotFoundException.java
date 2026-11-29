package tn.esprit.restaurant.common.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " avec l'id " + id + " introuvable");
    }
}