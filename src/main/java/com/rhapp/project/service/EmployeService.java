package com.rhapp.project.service;

import com.rhapp.project.model.Employe;
import com.rhapp.project.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeService implements EmployeServiceInterface {

    private final EmployeRepository employeRepository;

    public EmployeService(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }

    @Override
    public List<Employe> getAllEmployes() {
        return employeRepository.findAll();
    }

    @Override
    public Employe getEmployeByEmail(String email) {
        return employeRepository.findByEmail(email);
    }

    @Override
    public void supprimerEmploye(int id) {
        employeRepository.delete(id);
    }

    @Override
    public Employe getEmployeById(int id) {
        return employeRepository.findById(id);
    }

    @Override
    public void sauvegarderEmploye(Employe employe) {
        if (employe.getSalaireBase() < 3000) {
            throw new IllegalArgumentException("Le salaire ne peut pas être inférieur au SMIG (3000 DH)");
        }

        if (employe.getId() > 0) {
            employeRepository.update(employe);
        } else {
            employeRepository.save(employe);
        }
    }

    @Override
    public void updateProfil(Employe emp) {
        employeRepository.updateProfil(emp);
    }
    @Override
    public boolean verifierAncienMotDePasse(int id, String oldPassword) {
        Employe emp = employeRepository.findById(id);
        return emp != null && emp.getPassword().equals(oldPassword);
    }

    @Override
    public void updatePassword(int id, String newPassword) {
        employeRepository.updatePassword(id, newPassword);
    }
    @Override
    public List<Employe> getEmployesBySuperviseurId(int id) {
        return employeRepository.findBySuperviseurId(id);
    }

}