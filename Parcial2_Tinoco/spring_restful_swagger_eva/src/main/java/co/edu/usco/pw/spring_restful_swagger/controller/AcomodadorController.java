package co.edu.usco.pw.spring_restful_swagger.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AcomodadorController {

    @GetMapping("/acomodador")
    public String acomodadorHome(Authentication authentication) {
        boolean hasAcomodador = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals("ROLE_ACOMODADOR"));

        if (!hasAcomodador) {
            throw new AccessDeniedException("No tienes permisos para acceder al panel de acomodador");
        }

        return "acomodador";
    }
}
