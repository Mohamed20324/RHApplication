package com.rhapp.project.service;

import com.rhapp.project.model.Superviseur;
import java.util.List;

public interface SuperviseurServiceInterface {
    List<Superviseur> getAllSuperviseurs();
    Superviseur getSuperviseurById(int id);
    void sauvegarderSuperviseur(Superviseur superviseur);
    void supprimerSuperviseur(int id);
    Superviseur getSuperviseurByEmail(String email);
    boolean verifierAncienMotDePasse(int id, String oldPassword);
    void updatePassword(int id, String newPassword);

}