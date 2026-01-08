package com.rhapp.project.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;

public class Employe {
    private int id;
    private String nom;
    private String prenom;
    private int age;
    private String fonction;
    private Date dateRecrutement;
    private double salaireBase;
    private String email;
    private String password;
    private Integer superviseurId;
    public Employe() {
    }
    public Employe(String nom, String prenom, int age, String fonction, Date dateRecrutement, double salaireBase, String email, String password, Integer superviseurId) {
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.fonction = fonction;
        this.dateRecrutement = dateRecrutement;
        this.salaireBase = salaireBase;
        this.email = email;
        this.password = password;
        this.superviseurId = superviseurId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public Date getDateRecrutement() {
        return dateRecrutement;
    }

    public void setDateRecrutement(Date dateRecrutement) {
        this.dateRecrutement = dateRecrutement;
    }

    public double getSalaireBase() {
        return salaireBase;
    }

    public void setSalaireBase(double salaireBase) {
        this.salaireBase = salaireBase;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getSuperviseurId() {
        return superviseurId;
    }

    public void setSuperviseurId(Integer superviseurId) {
        this.superviseurId = superviseurId;
    }
    @Override
    public String toString() {
        return "Employe{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", fonction='" + fonction + '\'' +
                '}';
    }
    public int getAnneeAnciennete() {
        if (this.dateRecrutement == null) return 0;

        LocalDate dateEmb = this.dateRecrutement.toLocalDate();
        LocalDate now = LocalDate.now();

        return Period.between(dateEmb, now).getYears();
    }

    public double getTauxAnciennete() {
        int annees = getAnneeAnciennete();

        if (annees >= 25) return 0.25;
        if (annees >= 20) return 0.20;
        if (annees >= 12) return 0.15;
        if (annees >= 5)  return 0.10;
        if (annees >= 2)  return 0.05;

        return 0.0;
    }
    public double getMontantPrime() {
        return this.salaireBase * getTauxAnciennete();
    }
}