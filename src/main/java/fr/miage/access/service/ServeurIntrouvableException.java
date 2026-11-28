package fr.miage.access.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ServeurIntrouvableException extends RuntimeException{
    public ServeurIntrouvableException(Long id) {
        super("Serveur introuvable : " + id);
    }
}
