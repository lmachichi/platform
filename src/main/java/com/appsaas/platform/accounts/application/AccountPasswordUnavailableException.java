package com.appsaas.platform.accounts.application;

/** Indique qu’un ancien hash de compte ne permet pas de restituer le secret. */
public class AccountPasswordUnavailableException extends RuntimeException {
    /** @param message explication destinée au client de l’API. */
    public AccountPasswordUnavailableException(String message) { super(message); }
}
