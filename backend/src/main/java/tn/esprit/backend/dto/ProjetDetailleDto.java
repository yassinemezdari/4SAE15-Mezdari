package tn.esprit.backend.dto;

import jakarta.validation.constraints.NotBlank;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

public record ProjetDetailleDto(
        Long id,
        @NotBlank(message = "La description est obligatoire") String description,
        String technologie,
        Double coutProvisoire,
        LocalDate dateDebut,
        ReferenceDto projet) {

    public ProjetDetaille versEntite() {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setId(id);
        detail.setDescription(description);
        detail.setTechnologie(technologie);
        detail.setCoutProvisoire(coutProvisoire);
        detail.setDateDebut(dateDebut);
        if (projet != null) {
            Projet lien = new Projet();
            lien.setId(projet.id());
            detail.setProjet(lien);
        }
        return detail;
    }
}
