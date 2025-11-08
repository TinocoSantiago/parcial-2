package co.edu.usco.pw.spring_restful_swagger.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        // Redirige según rol. Prioridad: ADMINISTRADOR, ACOMODADOR, CLIENTE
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
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }

        if (isAcomodador) {
            response.sendRedirect(request.getContextPath() + "/acomodador");
            return;
        }

        if (isCliente) {
            response.sendRedirect(request.getContextPath() + "/user");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/home");
    }
}