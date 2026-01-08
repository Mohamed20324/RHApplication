package com.rhapp.project.service;

import com.rhapp.project.dto.DashboardStats;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class DirecteurService implements DirecteurServiceInterface {

    private final EmployeServiceInterface employeService;
    private final SuperviseurServiceInterface superviseurService;

    public DirecteurService(EmployeServiceInterface employeService, SuperviseurServiceInterface superviseurService) {
        this.employeService = employeService;
        this.superviseurService = superviseurService;
    }

    @Override
    public DashboardStats computeDashboardStats() {
        List<Superviseur> superviseurs = superviseurService.getAllSuperviseurs();
        List<Employe> employesBruts = employeService.getAllEmployes();
        employesBruts.removeIf(emp ->
                superviseurs.stream().anyMatch(sup ->
                        Objects.equals(sup.getEmail(), emp.getEmail()) && sup.getGrade() != null && !sup.getGrade().isEmpty()
                )
        );

        superviseurs.removeIf(sup -> sup.getGrade() == null || sup.getGrade().isEmpty());

        int nbEmployes = employesBruts.size();
        int nbSuperviseurs = superviseurs.size();

        double masseSalariale = 0;
        for (Superviseur s : superviseurs) {
            masseSalariale += s.getSalaireBase() + s.getMontantPrime();
        }

        for (Employe e : employesBruts) {
            masseSalariale += e.getSalaireBase() + e.getMontantPrime();
        }

        return new DashboardStats(nbEmployes, nbSuperviseurs, masseSalariale);
    }
}
