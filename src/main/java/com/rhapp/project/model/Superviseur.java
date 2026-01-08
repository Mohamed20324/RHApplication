package com.rhapp.project.model;

import java.sql.Date;

public class Superviseur extends Employe {

    private String grade;
    private String nomEquipe;

    public Superviseur() {
        super();
    }

    public Superviseur(String nom, String prenom, int age, String fonction, Date dateRecrutement, double salaireBase, String email, String password, String grade, String nomEquipe) {
        super(nom, prenom, age, fonction, dateRecrutement, salaireBase, email, password, null);
        this.grade = grade;
        this.nomEquipe = nomEquipe;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getNomEquipe() {
        return nomEquipe;
    }

    public void setNomEquipe(String nomEquipe) {
        this.nomEquipe = nomEquipe;
    }
    public double getPrimeGrade() {
        if (this.grade == null) {
            return 0.0;
        }
        if (this.grade.equalsIgnoreCase("Senior")) {
            return 3000.0;
        } else if (this.grade.equalsIgnoreCase("Junior")) {
            return 1000.0;
        }
        return 0.0;
    }
    @Override
    public double getMontantPrime() {
        return super.getMontantPrime() + getPrimeGrade();
    }


    @Override
    public String toString() {
        return "Superviseur{" +
                "nom='" + getNom() + '\'' +
                ", grade='" + grade + '\'' +
                ", equipe='" + nomEquipe + '\'' +
                '}';
    }
}