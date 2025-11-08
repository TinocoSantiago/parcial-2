package co.edu.usco.pw.spring_restful_swagger.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin")
    public String adminHome(Authentication authentication) {
        // Comprobar que el principal tiene rol ADMINISTRADOR
        boolean hasAdminRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ADMINISTRADOR"));

        if (!hasAdminRole) {
            throw new AccessDeniedException("No tienes permisos para acceder al panel de administrador");
        }

        return "admin";
    }

    @GetMapping("/user")
    public String userHome(Authentication authentication) {
        // Evitar que administradores accedan al panel de usuario
        boolean hasAdminRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ADMINISTRADOR"));

        if (hasAdminRole) {
            throw new AccessDeniedException("Los administradores no pueden acceder al panel de usuario");
        }

        // Comprobar rol CLIENTE
        boolean hasUserRole = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_CLIENTE"));

        if (!hasUserRole) {
            throw new AccessDeniedException("No tienes permisos para acceder al panel de usuario");
        }

        return "user";
    }
}