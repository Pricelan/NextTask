package io.github.pricelan.nexttask.service;

public class KeineBerechtigungException extends RuntimeException {
    public KeineBerechtigungException(String meldung) {
        super(meldung);
    }
}