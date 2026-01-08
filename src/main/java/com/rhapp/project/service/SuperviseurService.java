package com.rhapp.project.service;

import com.rhapp.project.model.Superviseur;
import com.rhapp.project.repository.SuperviseurRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SuperviseurService implements SuperviseurServiceInterface {

    private final SuperviseurRepository superviseurRepository;

    public SuperviseurService(SuperviseurRepository superviseurRepository) {
        this.superviseurRepository = superviseurRepository;
    }

    @Override
    public List<Superviseur> getAllSuperviseurs() {
        return superviseurRepository.findAll();
    }

    @Override
    public Superviseur getSuperviseurById(int id) {
        return superviseurRepository.findById(id);
    }

    @Override
    public void sauvegarderSuperviseur(Superviseur superviseur) {
        if (superviseur.getId() > 0) {
            superviseurRepository.update(superviseur);
        } else {
            superviseurRepository.save(superviseur);
        }
    }

    @Override
    public void supprimerSuperviseur(int id) {
        superviseurRepository.delete(id);
    }

    @Override
    public Superviseur getSuperviseurByEmail(String email) {
        return superviseurRepository.findByEmail(email);
    }
    @Override
    public boolean verifierAncienMotDePasse(int id, String oldPassword) {
        Superviseur sup = superviseurRepository.findById(id);
        return sup != null && sup.getPassword().equals(oldPassword);
    }

    @Override
    public void updatePassword(int id, String newPassword) {
        superviseurRepository.updatePassword(id, newPassword);
    }


}