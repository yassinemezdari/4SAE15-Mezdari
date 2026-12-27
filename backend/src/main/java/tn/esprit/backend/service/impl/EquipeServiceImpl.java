package tn.esprit.backend.service.impl;

import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.backend.exception.RessourceIntrouvableException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@Service
@AllArgsConstructor
public class EquipeServiceImpl implements IEquipeService {

    EquipeRepository equipeRepository;
    EntrepriseRepository entrepriseRepository;
    ProjetRepository projetRepository;

    @Override
    public Equipe addEquipe(Equipe equipe) {
        equipe.setEntreprise(chargerEntreprise(equipe.getEntreprise()));
        return equipeRepository.save(equipe);
    }

    @Override
    @Transactional
    public Equipe updateEquipe(Equipe equipe) {
        // On modifie l'équipe existante : ses projets affectés sont conservés
        Equipe existant = trouverEquipe(equipe.getId());
        existant.setNom(equipe.getNom());
        existant.setSpecialite(equipe.getSpecialite());
        existant.setEntreprise(chargerEntreprise(equipe.getEntreprise()));
        return equipeRepository.save(existant);
    }

    @Override
    public void deleteEquipe(Long id) {
        equipeRepository.deleteById(id);
    }

    @Override
    public Equipe getEquipeById(Long id) {
        return trouverEquipe(id);
    }

    @Override
    public List<Equipe> getAllEquipes() {
        return equipeRepository.findAll();
    }

    @Override
    public List<Equipe> getEquipesByEntreprise(Long entrepriseId) {
        return equipeRepository.findByEntrepriseId(entrepriseId);
    }

    @Override
    public Equipe assignEquipeToEntreprise(Long equipeId, Long entrepriseId) {
        Equipe equipe = trouverEquipe(equipeId);
        Entreprise entreprise = trouverEntreprise(entrepriseId);
        equipe.setEntreprise(entreprise);
        return equipeRepository.save(equipe);
    }

    @Override
    @Transactional
    public Equipe assignEquipeToProjet(Long equipeId, Long projetId) {
        Equipe equipe = trouverEquipe(equipeId);
        Projet projet = trouverProjet(projetId);
        equipe.getProjets().add(projet);
        return equipeRepository.save(equipe);
    }

    private Entreprise trouverEntreprise(Long id) {
        return Optional.ofNullable(id).flatMap(entrepriseRepository::findById)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise", id));
    }

    private Equipe trouverEquipe(Long id) {
        return Optional.ofNullable(id).flatMap(equipeRepository::findById)
                .orElseThrow(() -> new RessourceIntrouvableException("Équipe", id));
    }

    private Projet trouverProjet(Long id) {
        return Optional.ofNullable(id).flatMap(projetRepository::findById)
                .orElseThrow(() -> new RessourceIntrouvableException("Projet", id));
    }

    /** Le client envoie seulement l'id : on recharge l'objet complet (404 s'il n'existe pas). */
    private Entreprise chargerEntreprise(Entreprise entreprise) {
        return entreprise == null ? null : trouverEntreprise(entreprise.getId());
    }
}
