package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

/**
 * Request payload for creating or updating an {@link Equipe}.
 * Only the identifier of the related entreprise is accepted, never the
 * managed JPA entity itself (Sonar rule java:S4684).
 */
public record EquipeRequest(Long id, String nom, String specialite, Long entrepriseId) {

    public Equipe toEntity() {
        Equipe equipe = Equipe.builder()
                .id(id)
                .nom(nom)
                .specialite(specialite)
                .build();
        if (entrepriseId != null) {
            equipe.setEntreprise(Entreprise.builder().id(entrepriseId).build());
        }
        return equipe;
    }
}
