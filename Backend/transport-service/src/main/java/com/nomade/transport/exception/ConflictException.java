package com.nomade.transport.exception;

/** -> 409 : véhicule déjà loué sur ces dates, navette complète, immatriculation en double. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
