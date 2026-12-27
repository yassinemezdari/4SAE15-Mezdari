package tn.esprit.backend.service.impl;

import java.util.Optional;
import tn.esprit.backend.exception.RessourceIntrouvableException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@Service
@AllArgsConstructor
public class ProjetDetailleServiceImpl implements IProjetDetailleService {

    ProjetDetailleRepository projetDetailleRepository;
    ProjetRepository projetRepository;

    @Override
    public ProjetDetaille addProjetDetaille(ProjetDetaille projetDetaille) {
        projetDetaille.setProjet(chargerProjet(projetDetaille.getProjet()));
        return projetDetailleRepository.save(projetDetaille);
    }

    @Override
    public ProjetDetaille updateProjetDetaille(ProjetDetaille projetDetaille) {
        ProjetDetaille existant = trouverProjetDetaille(projetDetaille.getId());
        existant.setDescription(projetDetaille.getDescription());
        existant.setTechnologie(projetDetaille.getTechnologie());
        existant.setCoutProvisoire(projetDetaille.getCoutProvisoire());
        existant.setDateDebut(projetDetaille.getDateDebut());
        existant.setProjet(chargerProjet(projetDetaille.getProjet()));
        return projetDetailleRepository.save(existant);
    }

    @Override
    public void deleteProjetDetaille(Long id) {
        projetDetailleRepository.deleteById(id);
    }

    @Override
    public ProjetDetaille getProjetDetailleById(Long id) {
        return trouverProjetDetaille(id);
    }

    @Override
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleRepository.findAll();
    }

    @Override
    public List<ProjetDetaille> getProjetDetaillesByProjet(Long projetId) {
        return projetDetailleRepository.findByProjetId(projetId);
    }

    @Override
    public ProjetDetaille assignProjetDetailleToProjet(Long projetDetailleId, Long projetId) {
        ProjetDetaille projetDetaille = trouverProjetDetaille(projetDetailleId);
        Projet projet = trouverProjet(projetId);
        projetDetaille.setProjet(projet);
        return projetDetailleRepository.save(projetDetaille);
    }

    private Projet trouverProjet(Long id) {
        return Optional.ofNullable(id).flatMap(projetRepository::findById)
                .orElseThrow(() -> new RessourceIntrouvableException("Projet", id));
    }

    private ProjetDetaille trouverProjetDetaille(Long id) {
        return Optional.ofNullable(id).flatMap(projetDetailleRepository::findById)
                .orElseThrow(() -> new RessourceIntrouvableException("Projet détaillé", id));
    }

    /** Le client envoie seulement l'id : on recharge l'objet complet (404 s'il n'existe pas). */
    private Projet chargerProjet(Projet projet) {
        return projet == null ? null : trouverProjet(projet.getId());
    }
}
