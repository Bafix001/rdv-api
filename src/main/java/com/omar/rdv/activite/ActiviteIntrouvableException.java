package com.omar.rdv.activite;

public class ActiviteIntrouvableException extends RuntimeException {
    public ActiviteIntrouvableException() {
        super("Activité introuvable");
    }
}
