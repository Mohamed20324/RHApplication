package com.rhapp.project.controller;

import com.rhapp.project.model.Directeur;
import com.rhapp.project.model.Employe;
import com.rhapp.project.model.Superviseur;
import com.rhapp.project.service.LoginService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if ("DIRECTEUR".equals(role)) return "redirect:/directeur/dashboard";
        if ("SUPERVISEUR".equals(role)) return "redirect:/superviseur/dashboard";
        if ("EMPLOYE".equals(role)) return "redirect:/employe/dashboard";

        return "login";
    }

    @PostMapping("/login")
    public String validerLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session) {
        Directeur dir = loginService.loginDirecteur(email, password);
        if (dir != null) {
            session.setAttribute("user", dir);
            session.setAttribute("role", "DIRECTEUR");
            return "redirect:/directeur/dashboard";
        }

        // 2. Test Superviseur
        Superviseur sup = loginService.loginSuperviseur(email, password);
        if (sup != null) {
            session.setAttribute("user", sup);
            session.setAttribute("role", "SUPERVISEUR");
            return "redirect:/superviseur/dashboard";
        }

        // 3. Test Employé
        Employe emp = loginService.loginEmploye(email, password);
        if (emp != null) {
            session.setAttribute("user", emp);
            session.setAttribute("role", "EMPLOYE");
            return "redirect:/employe/dashboard";
        }
        return "redirect:/login?error=true";
    }
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}