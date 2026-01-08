package com.rhapp.project.controller;

import com.rhapp.project.model.Directeur;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import com.rhapp.project.repository.SuperviseurRepository;
import com.rhapp.project.service.EmployeServiceInterface;
import com.rhapp.project.service.SuperviseurServiceInterface;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/directeur")
public class DirecteurController {

    private final EmployeServiceInterface employeService;
    private final SuperviseurServiceInterface superviseurService;
    private final SuperviseurRepository superviseurRepository;
    private final com.rhapp.project.service.DirecteurServiceInterface directeurService;

    public DirecteurController(EmployeServiceInterface employeService, SuperviseurServiceInterface superviseurService, SuperviseurRepository superviseurRepository, com.rhapp.project.service.DirecteurServiceInterface directeurService) {
        this.employeService = employeService;
        this.superviseurService = superviseurService;
        this.superviseurRepository = superviseurRepository;
        this.directeurService = directeurService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";

        Directeur directeur = (Directeur) session.getAttribute("user");
        model.addAttribute("directeur", directeur);
        com.rhapp.project.dto.DashboardStats stats = directeurService.computeDashboardStats();
        model.addAttribute("nbEmployes", stats.getNbEmployes());
        model.addAttribute("nbSuperviseurs", stats.getNbSuperviseurs());
        model.addAttribute("masseSalariale", stats.getMasseSalariale());
        return "directeur/dashboard";
    }

    @GetMapping("/employes")
    public String afficherEmployes(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("employes", employeService.getAllEmployes());
        return "directeur/gestion_employes";
    }

    @GetMapping("/employes/nouveau")
    public String afficherFormulaireAjoutEmploye(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("employe", new Employe());
        model.addAttribute("listeSuperviseurs", superviseurService.getAllSuperviseurs());
        return "directeur/form_employe";
    }

    @GetMapping("/employes/edit")
    public String afficherFormulaireModifEmploye(@RequestParam int id, Model model, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("employe", employeService.getEmployeById(id));
        model.addAttribute("listeSuperviseurs", superviseurService.getAllSuperviseurs());
        return "directeur/form_employe";
    }

    @PostMapping("/employes/save")
    public String enregistrerEmploye(@ModelAttribute Employe employe, HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        try {
            employeService.sauvegarderEmploye(employe);
            return "redirect:/directeur/employes";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("employe", employe);
            return "directeur/form_employe";
        }
    }

    @GetMapping("/employes/delete")
    public String supprimerEmploye(@RequestParam int id, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        employeService.supprimerEmploye(id);
        return "redirect:/directeur/employes";
    }

    @GetMapping("/superviseurs")
    public String afficherSuperviseurs(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("superviseurs", superviseurService.getAllSuperviseurs());
        return "directeur/gestion_superviseurs";
    }

    @GetMapping("/superviseurs/nouveau")
    public String formAjoutSuperviseur(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("superviseur", new Superviseur());
        return "directeur/form_superviseur";
    }

    @GetMapping("/superviseurs/edit")
    public String formModifSuperviseur(@RequestParam int id, HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("superviseur", superviseurService.getSuperviseurById(id));
        return "directeur/form_superviseur";
    }

    @PostMapping("/superviseurs/save")
    public String saveSuperviseur(@ModelAttribute Superviseur superviseur, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        superviseurService.sauvegarderSuperviseur(superviseur);
        return "redirect:/directeur/superviseurs";
    }

    @GetMapping("/superviseurs/delete")
    public String deleteSuperviseur(@RequestParam int id, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        superviseurService.supprimerSuperviseur(id);
        return "redirect:/directeur/superviseurs";
    }

    @GetMapping("/salaires")
    public String afficherSalaires(HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";

        List<Superviseur> superviseurs = superviseurService.getAllSuperviseurs();
        List<Employe> employesBruts = employeService.getAllEmployes();
        employesBruts.removeIf(emp ->
            superviseurs.stream().anyMatch(sup ->
                Objects.equals(sup.getEmail(), emp.getEmail()) && sup.getGrade() != null && !sup.getGrade().isEmpty()
            )
        );

        superviseurs.removeIf(sup -> sup.getGrade() == null || sup.getGrade().isEmpty());

        double totalSalaires = 0;

        for (Superviseur s : superviseurs) {
            totalSalaires += s.getSalaireBase() + s.getMontantPrime();
        }

        for (Employe e : employesBruts) {
            totalSalaires += e.getSalaireBase() + e.getMontantPrime();
        }

        model.addAttribute("superviseurs", superviseurs);
        model.addAttribute("employes", employesBruts);
        model.addAttribute("totalSalaires", totalSalaires);

        return "directeur/gestion_salaires";
    }

    @GetMapping("/salaires/fiche")
    public String genererFichePaie(@RequestParam int id,
                                   @RequestParam(defaultValue = "emp") String type,
                                   HttpSession session, Model model) {
        if (!verifierSession(session)) return "redirect:/login";

        Employe emp;

        if ("sup".equals(type)) {
            emp = superviseurService.getSuperviseurById(id);
        } else {
            emp = employeService.getEmployeById(id);
        }

        double salaireBase = emp.getSalaireBase();
        double prime = 0;
        try {
            prime = emp.getMontantPrime();
        } catch (Exception e) {
            prime = 0;
        }

        double salaireBrut = salaireBase + prime;
        double salaireNet = salaireBrut;

        model.addAttribute("emp", emp);
        model.addAttribute("salaireBase", salaireBase);
        model.addAttribute("prime", prime);
        model.addAttribute("salaireBrut", salaireBrut);
        model.addAttribute("salaireNet", salaireNet);
        model.addAttribute("date", java.time.LocalDate.now());
        model.addAttribute("tauxAnciennete", (int)(emp.getTauxAnciennete() * 100));

        return "directeur/fiche_paie";
    }

    @GetMapping("/employes/promouvoir")
    public String afficherFormulairePromotion(@RequestParam int id, Model model, HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        model.addAttribute("employe", employeService.getEmployeById(id));
        return "directeur/form_promotion";
    }

    @PostMapping("/employes/confirmer-promotion")
    public String confirmerPromotion(@RequestParam int id,
                                     @RequestParam String grade,
                                     @RequestParam String nomEquipe,
                                     @RequestParam double nouveauSalaire,
                                     HttpSession session) {
        if (!verifierSession(session)) return "redirect:/login";
        superviseurRepository.promouvoirEmploye(id, grade, nomEquipe, nouveauSalaire);
        return "redirect:/directeur/employes?successPromotion";
    }

    private boolean verifierSession(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && role.equals("DIRECTEUR");
    }
}