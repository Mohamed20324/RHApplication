package com.rhapp.project.controller;

import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import com.rhapp.project.service.EmployeServiceInterface;
import com.rhapp.project.service.SuperviseurServiceInterface;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/superviseur")
public class SuperviseurController {

    private final SuperviseurServiceInterface superviseurService;
    private final EmployeServiceInterface employeService;

    public SuperviseurController(SuperviseurServiceInterface superviseurService, EmployeServiceInterface employeService) {
        this.superviseurService = superviseurService;
        this.employeService = employeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Superviseur superviseur = (Superviseur) session.getAttribute("user");
        if (superviseur == null) return "redirect:/login";

        List<Employe> equipe = employeService.getEmployesBySuperviseurId(superviseur.getId());
        double masseSalariale = 0;
        double ageTotal = 0;
        for (Employe e : equipe) {
            masseSalariale += e.getSalaireBase();
            ageTotal += e.getAge();
        }

        model.addAttribute("superviseur", superviseur);
        model.addAttribute("nombreMembres", equipe.size());
        model.addAttribute("masseSalariale", masseSalariale);
        model.addAttribute("moyenneAge", equipe.isEmpty() ? 0 : (int) (ageTotal / equipe.size()));

        return "superviseur/dashboard";
    }

    @GetMapping("/equipe")
    public String afficherEquipe(HttpSession session, Model model) {
        Superviseur superviseur = (Superviseur) session.getAttribute("user");
        if (superviseur == null) return "redirect:/login";
        List<Employe> equipe = employeService.getEmployesBySuperviseurId(superviseur.getId());
        model.addAttribute("equipe", equipe);
        return "superviseur/mon_equipe";
    }

    @GetMapping("/employe/details")
    public String afficherDetailsEmploye(@RequestParam int id, HttpSession session, Model model) {
        Superviseur superviseur = (Superviseur) session.getAttribute("user");
        if (superviseur == null) return "redirect:/login";

        Employe employe = employeService.getEmployeById(id);
        // Vérifier que l'employé existe
        if (employe == null) {
            return "redirect:/superviseur/dashboard?error=not_found";
        }

        Integer supId = employe.getSuperviseurId();
        if (supId == null || !supId.equals(superviseur.getId())) {
            return "redirect:/superviseur/dashboard?error=access_denied";
        }
        double prime = employe.getMontantPrime();
        int taux = (int) (employe.getTauxAnciennete() * 100);

        model.addAttribute("emp", employe);
        model.addAttribute("prime", prime);
        model.addAttribute("taux", taux);

        return "superviseur/details_employe";
    }

    @GetMapping("/profil")
    public String monProfil(HttpSession session, Model model) {
        Superviseur sessionSup = (Superviseur) session.getAttribute("user");
        if (sessionSup == null) return "redirect:/login";

        Superviseur sup = superviseurService.getSuperviseurById(sessionSup.getId());
        model.addAttribute("utilisateur", sup);
        model.addAttribute("typeCompte", "Superviseur");
        model.addAttribute("roleUrl", "superviseur");

        return "commun/mon_profil";
    }

    @PostMapping("/profil/password")
    public String changerMotDePasse(@RequestParam String oldPassword,
                                    @RequestParam String newPassword,
                                    @RequestParam String confirmPassword,
                                    HttpSession session) {
        Superviseur sessionSup = (Superviseur) session.getAttribute("user");
        if (sessionSup == null) return "redirect:/login";

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/superviseur/profil?error=match";
        }

        if (!superviseurService.verifierAncienMotDePasse(sessionSup.getId(), oldPassword)) {
            return "redirect:/superviseur/profil?error=old";
        }

        superviseurService.updatePassword(sessionSup.getId(), newPassword);

        sessionSup.setPassword(newPassword);
        session.setAttribute("user", sessionSup);

        return "redirect:/superviseur/profil?success";
    }
}