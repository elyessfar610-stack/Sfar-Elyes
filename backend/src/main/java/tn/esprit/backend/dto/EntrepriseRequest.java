package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

/**
 * Request payload for creating or updating an {@link Entreprise}.
 * Keeping the API contract separate from the JPA entity prevents
 * mass-assignment vulnerabilities (Sonar rule java:S4684).
 */
public record EntrepriseRequest(Long id, String nom, String adresse) {

    public Entreprise toEntity() {
        return Entreprise.builder()
                .id(id)
                .nom(nom)
                .adresse(adresse)
                .build();
    }
}
