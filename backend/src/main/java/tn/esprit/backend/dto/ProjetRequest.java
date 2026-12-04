package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

/**
 * Request payload for creating or updating a {@link Projet}
 * (Sonar rule java:S4684 — no JPA entity exposed as request body).
 */
public record ProjetRequest(Long id, String sujet) {

    public Projet toEntity() {
        return Projet.builder()
                .id(id)
                .sujet(sujet)
                .build();
    }
}
