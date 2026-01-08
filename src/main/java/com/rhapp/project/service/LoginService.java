package com.rhapp.project.service;

import com.rhapp.project.model.Directeur;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import com.rhapp.project.repository.DirecteurRepository;
import com.rhapp.project.repository.EmployeRepository;
import com.rhapp.project.repository.SuperviseurRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements LoginServiceInterface {

    private final DirecteurRepository directeurRepo;
    private final SuperviseurRepository superviseurRepo;
    private final EmployeRepository employeRepo;

    public LoginService(DirecteurRepository directeurRepo, SuperviseurRepository superviseurRepo, EmployeRepository employeRepo) {
        this.directeurRepo = directeurRepo;
        this.superviseurRepo = superviseurRepo;
        this.employeRepo = employeRepo;
    }

    @Override
    public Directeur loginDirecteur(String email, String password) {
        Directeur dir = directeurRepo.findByEmail(email);
        if (dir != null && dir.getPassword().equals(password)) {
            return dir;
        }
        return null;
    }

    @Override
    public Superviseur loginSuperviseur(String email, String password) {
        Superviseur sup = superviseurRepo.findByEmail(email);
        if (sup != null && sup.getPassword().equals(password)) {
            return sup;
        }
        return null;
    }

    @Override
    public Employe loginEmploye(String email, String password) {
        Employe emp = employeRepo.findByEmail(email);
        if (emp != null && emp.getPassword().equals(password)) {
            return emp;
        }
        return null;
    }
}