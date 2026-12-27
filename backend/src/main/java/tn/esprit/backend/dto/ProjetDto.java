package tn.esprit.backend.dto;

import jakarta.validation.constraints.NotBlank;
import tn.esprit.backend.entity.Projet;

public record ProjetDto(
        Long id,
        @NotBlank(message = "Le sujet du projet est obligatoire") String sujet) {

    public Projet versEntite() {
        Projet projet = new Projet();
        projet.setId(id);
        projet.setSujet(sujet);
        return projet;
    }
}
