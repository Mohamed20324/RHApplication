package com.rhapp.project.dto;

public class DashboardStats {
    private final int nbEmployes;
    private final int nbSuperviseurs;
    private final double masseSalariale;

    public DashboardStats(int nbEmployes, int nbSuperviseurs, double masseSalariale) {
        this.nbEmployes = nbEmployes;
        this.nbSuperviseurs = nbSuperviseurs;
        this.masseSalariale = masseSalariale;
    }

    public int getNbEmployes() {
        return nbEmployes;
    }

    public int getNbSuperviseurs() {
        return nbSuperviseurs;
    }

    public double getMasseSalariale() {
        return masseSalariale;
    }
}
