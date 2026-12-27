package tn.esprit.backend.service.impl;

import tn.esprit.backend.exception.RessourceIntrouvableException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@Service
@AllArgsConstructor
public class ProjetServiceImpl implements IProjetService {

    ProjetRepository projetRepository;

    @Override
    public Projet addProjet(Projet projet) {
        return projetRepository.save(projet);
    }

    @Override
    public Projet updateProjet(Projet projet) {
        if (projet.getId() == null || !projetRepository.existsById(projet.getId())) {
            throw new RessourceIntrouvableException("Projet", projet.getId());
        }
        return projetRepository.save(projet);
    }

    @Override
    public void deleteProjet(Long id) {
        projetRepository.deleteById(id);
    }

    @Override
    public Projet getProjetById(Long id) {
        return projetRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Projet", id));
    }

    @Override
    public List<Projet> getAllProjets() {
        return projetRepository.findAll();
    }
}
