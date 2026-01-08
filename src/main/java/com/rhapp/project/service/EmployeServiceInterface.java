package com.rhapp.project.service;

import com.rhapp.project.model.Employe;
import java.util.List;

public interface EmployeServiceInterface {
    List<Employe> getAllEmployes();
    Employe getEmployeByEmail(String email);
    void supprimerEmploye(int id);
    Employe getEmployeById(int id);
    void sauvegarderEmploye(Employe employe);
    void updateProfil(Employe emp);
    boolean verifierAncienMotDePasse(int id, String oldPassword);
    void updatePassword(int id, String newPassword);
    List<Employe> getEmployesBySuperviseurId(int id);
}
