package com.example.securetask.exception;

/**
 * Levée quand une tâche n'existe pas OU appartient à un autre utilisateur.
 * Les deux cas renvoient la même réponse 404 : un attaquant ne peut pas
 * deviner quels identifiants existent.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Tâche introuvable : " + id);
    }
}
