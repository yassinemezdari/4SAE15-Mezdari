package tn.esprit.backend.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "projets_detailles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProjetDetaille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    private String technologie;

    private Double coutProvisoire;

    private LocalDate dateDebut;

    @ManyToOne
    private Projet projet;
}
