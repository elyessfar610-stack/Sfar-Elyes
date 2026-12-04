package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

/**
 * Request payload for creating or updating a {@link ProjetDetaille}.
 * Only the identifier of the related projet is accepted, never the managed
 * JPA entity itself (Sonar rule java:S4684).
 */
public record ProjetDetailleRequest(
        Long id,
        String description,
        String technologie,
        Double coutProvisoire,
        LocalDate dateDebut,
        Long projetId) {

    public ProjetDetaille toEntity() {
        ProjetDetaille projetDetaille = ProjetDetaille.builder()
                .id(id)
                .description(description)
                .technologie(technologie)
                .coutProvisoire(coutProvisoire)
                .dateDebut(dateDebut)
                .build();
        if (projetId != null) {
            projetDetaille.setProjet(Projet.builder().id(projetId).build());
        }
        return projetDetaille;
    }
}
