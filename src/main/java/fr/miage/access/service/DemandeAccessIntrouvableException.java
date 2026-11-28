package fr.miage.access.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)

public class DemandeAccessIntrouvableException extends RuntimeException{
    public DemandeAccessIntrouvableException(String message) {
        super(message);
    }
}
