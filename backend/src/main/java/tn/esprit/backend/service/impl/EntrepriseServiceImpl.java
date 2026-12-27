package tn.esprit.backend.service.impl;

import tn.esprit.backend.exception.RessourceIntrouvableException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@Service
@AllArgsConstructor
public class EntrepriseServiceImpl implements IEntrepriseService {

    EntrepriseRepository entrepriseRepository;

    @Override
    public Entreprise addEntreprise(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public Entreprise updateEntreprise(Entreprise entreprise) {
        if (entreprise.getId() == null || !entrepriseRepository.existsById(entreprise.getId())) {
            throw new RessourceIntrouvableException("Entreprise", entreprise.getId());
        }
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public void deleteEntreprise(Long id) {
        entrepriseRepository.deleteById(id);
    }

    @Override
    public Entreprise getEntrepriseById(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise", id));
    }

    @Override
    public List<Entreprise> getAllEntreprises() {
        return entrepriseRepository.findAll();
    }
}
