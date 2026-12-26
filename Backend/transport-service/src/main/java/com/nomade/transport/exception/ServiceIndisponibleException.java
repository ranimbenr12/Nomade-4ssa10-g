package com.nomade.transport.exception;

/** -> 503 : un service appelé en synchrone (Booking) ne répond pas. */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
