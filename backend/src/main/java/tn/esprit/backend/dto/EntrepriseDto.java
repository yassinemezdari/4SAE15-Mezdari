package tn.esprit.backend.dto;

import jakarta.validation.constraints.NotBlank;
import tn.esprit.backend.entity.Entreprise;

public record EntrepriseDto(
        Long id,
        @NotBlank(message = "Le nom de l'entreprise est obligatoire") String nom,
        String adresse) {

    public Entreprise versEntite() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(id);
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }
}
