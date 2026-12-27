package tn.esprit.backend.dto;

import jakarta.validation.constraints.NotBlank;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

public record EquipeDto(
        Long id,
        @NotBlank(message = "Le nom de l'équipe est obligatoire") String nom,
        String specialite,
        ReferenceDto entreprise) {

    public Equipe versEntite() {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        if (entreprise != null) {
            Entreprise lien = new Entreprise();
            lien.setId(entreprise.id());
            equipe.setEntreprise(lien);
        }
        return equipe;
    }
}
