package co.edu.usco.pw.spring_restful_swagger.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping({"/", "/home"})
    public String home(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "login"; // no autenticado -> mostrar login
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ADMINISTRADOR"));

        boolean isAcomodador = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ACOMODADOR"));

        boolean isCliente = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_CLIENTE"));

        if (isAdmin) {
            return "redirect:/admin";
        }

        if (isAcomodador) {
            return "redirect:/acomodador";
        }

        if (isCliente) {
            return "redirect:/user";
        }

        return "home";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }
}