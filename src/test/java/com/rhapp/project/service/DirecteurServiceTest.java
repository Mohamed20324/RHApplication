package com.rhapp.project.service;

import com.rhapp.project.dto.DashboardStats;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DirecteurServiceTest {

    private EmployeServiceInterface employeService;
    private SuperviseurServiceInterface superviseurService;
    private DirecteurService directeurService;

    @BeforeEach
    public void setUp() {
        employeService = mock(EmployeServiceInterface.class);
        superviseurService = mock(SuperviseurServiceInterface.class);
        directeurService = new DirecteurService(employeService, superviseurService);
    }

    @Test
    public void testComputeDashboardStats_noDuplicates() {
        Superviseur s1 = new Superviseur();
        s1.setEmail("sup1@example.com");
        s1.setSalaireBase(10000.0);
        s1.setGrade("Senior");

        Superviseur s2 = new Superviseur();
        s2.setEmail("sup2@example.com");
        s2.setSalaireBase(8000.0);
        s2.setGrade("Junior");

        Employe e1 = new Employe();
        e1.setEmail("e1@example.com");
        e1.setSalaireBase(4000.0);

        Employe e2 = new Employe();
        e2.setEmail("e2@example.com");
        e2.setSalaireBase(3500.0);

        Employe e3 = new Employe();
        e3.setEmail("e3@example.com");
        e3.setSalaireBase(3000.0);

        List<Superviseur> supList = Arrays.asList(s1, s2);
        List<Employe> empList = Arrays.asList(e1, e2, e3);

        when(superviseurService.getAllSuperviseurs()).thenReturn(supList);
        when(employeService.getAllEmployes()).thenReturn(empList);

        DashboardStats stats = directeurService.computeDashboardStats();

        assertEquals(3, stats.getNbEmployes());
        assertEquals(2, stats.getNbSuperviseurs());
        // masse: s1 (10000 + 3000) + s2 (8000 + 1000) + e1(4000) + e2(3500) + e3(3000)
        assertEquals(32500.0, stats.getMasseSalariale(), 0.001);
    }

    @Test
    public void testComputeDashboardStats_withPromotionDuplicate() {
        Superviseur s1 = new Superviseur();
        s1.setEmail("sup1@example.com");
        s1.setSalaireBase(10000.0);
        s1.setGrade("Senior");

        Superviseur s2 = new Superviseur();
        s2.setEmail("sup2@example.com");
        s2.setSalaireBase(8000.0);
        s2.setGrade("Junior");

        // Employee with same email as s1 (promoted)
        Employe e1 = new Employe();
        e1.setEmail("sup1@example.com");
        e1.setSalaireBase(4000.0);

        Employe e2 = new Employe();
        e2.setEmail("e2@example.com");
        e2.setSalaireBase(3500.0);

        Employe e3 = new Employe();
        e3.setEmail("e3@example.com");
        e3.setSalaireBase(3000.0);

        List<Superviseur> supList = Arrays.asList(s1, s2);
        List<Employe> empList = Arrays.asList(e1, e2, e3);

        when(superviseurService.getAllSuperviseurs()).thenReturn(supList);
        when(employeService.getAllEmployes()).thenReturn(empList);

        DashboardStats stats = directeurService.computeDashboardStats();

        // e1 (with same email as s1) should be removed
        assertEquals(2, stats.getNbEmployes());
        assertEquals(2, stats.getNbSuperviseurs());
        // masse: s1 (10000 + 3000) + s2 (8000 + 1000) + e2(3500) + e3(3000)
        assertEquals(28500.0, stats.getMasseSalariale(), 0.001);
    }

    @Test
    public void testComputeDashboardStats_emptyLists() {
        when(superviseurService.getAllSuperviseurs()).thenReturn(Collections.emptyList());
        when(employeService.getAllEmployes()).thenReturn(Collections.emptyList());

        DashboardStats stats = directeurService.computeDashboardStats();

        assertEquals(0, stats.getNbEmployes());
        assertEquals(0, stats.getNbSuperviseurs());
        assertEquals(0.0, stats.getMasseSalariale(), 0.001);
    }
}
