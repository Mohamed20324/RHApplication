package com.rhapp.project.service;

import com.rhapp.project.model.Directeur;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;

public interface LoginServiceInterface {
    Directeur loginDirecteur(String email, String password);
    Superviseur loginSuperviseur(String email, String password);
    Employe loginEmploye(String email, String password);
}
