package dev.d4nilpzz.servicio;

public class CentroException extends Exception {
    public CentroException(String msg) {
        super(msg);
    }

    public CentroException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
