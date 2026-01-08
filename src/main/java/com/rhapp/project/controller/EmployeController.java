package com.rhapp.project.controller;

import com.rhapp.project.model.Employe;
import com.rhapp.project.service.EmployeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employe")
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }
    private boolean verifierSession(HttpSession session) {
        return session.getAttribute("user") instanceof Employe;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        Employe sessionUser = (Employe) session.getAttribute("user");
        Employe emp = employeService.getEmployeById(sessionUser.getId());

        // Calculs pour l'affichage
        double prime = emp.getMontantPrime();
        double salaireNet = emp.getSalaireBase() + prime;

        model.addAttribute("employe", emp);
        model.addAttribute("prime", prime);
        model.addAttribute("salaireNet", salaireNet);
        model.addAttribute("taux", (int)(emp.getTauxAnciennete() * 100));

        return "employe/dashboard";
    }

    @GetMapping("/profil")
    public String afficherProfil(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";

        Employe sessionUser = (Employe) session.getAttribute("user");

        Employe emp = employeService.getEmployeById(sessionUser.getId());
        model.addAttribute("employe", emp);
        model.addAttribute("utilisateur", emp);
        model.addAttribute("typeCompte", "Employé");
        model.addAttribute("roleUrl", "employe");

        return "employe/profil";
    }

    @PostMapping("/profil/update")
    public String mettreAJourProfil(@ModelAttribute Employe employeModifie, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        Employe sessionUser = (Employe) session.getAttribute("user");
        employeModifie.setId(sessionUser.getId());
        employeService.updateProfil(employeModifie);
        session.setAttribute("user", employeService.getEmployeById(sessionUser.getId()));

        return "redirect:/employe/profil?success";
    }
    @GetMapping("/ma-fiche")
    public String maFiche(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";

        Employe sessionUser = (Employe) session.getAttribute("user");
        Employe emp = employeService.getEmployeById(sessionUser.getId());

        // On reprend la logique de calcul
        double salaireBase = emp.getSalaireBase();
        double prime = emp.getMontantPrime();
        double salaireNet = salaireBase + prime;

        model.addAttribute("emp", emp);
        model.addAttribute("salaireBase", salaireBase);
        model.addAttribute("prime", prime);
        model.addAttribute("salaireBrut", salaireNet);
        model.addAttribute("salaireNet", salaireNet);
        model.addAttribute("date", java.time.LocalDate.now());
        model.addAttribute("tauxAnciennete", (int)(emp.getTauxAnciennete() * 100));

        return "directeur/fiche_paie";
    }
    @GetMapping("/mon-profil")
    public String monProfil(HttpSession session, Model model) {
        Employe sessionEmp = (Employe) session.getAttribute("user");
        if (sessionEmp == null) return "redirect:/login";

        Employe emp = employeService.getEmployeById(sessionEmp.getId());
        model.addAttribute("utilisateur", emp);
        model.addAttribute("typeCompte", "Employé");
        model.addAttribute("roleUrl", "employe");

        return "commun/mon_profil";
    }

    @PostMapping("/profil/password")
    public String changerMotDePasse(@RequestParam String oldPassword,
                                    @RequestParam String newPassword,
                                    @RequestParam String confirmPassword,
                                    HttpSession session) {
        Employe sessionEmp = (Employe) session.getAttribute("user");
        if (sessionEmp == null) return "redirect:/login";

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/employe/profil?error=match";
        }

        if (!employeService.verifierAncienMotDePasse(sessionEmp.getId(), oldPassword)) {
            return "redirect:/employe/profil?error=old";
        }

        employeService.updatePassword(sessionEmp.getId(), newPassword);

        sessionEmp.setPassword(newPassword);
        session.setAttribute("user", sessionEmp);

        return "redirect:/employe/profil?success";
    }
}