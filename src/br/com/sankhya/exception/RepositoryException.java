package br.com.sankhya.main.exception;

public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) {
        super(message,cause);
    }
}
