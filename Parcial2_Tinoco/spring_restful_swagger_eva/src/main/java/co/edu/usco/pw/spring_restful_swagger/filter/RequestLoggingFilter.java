package co.edu.usco.pw.spring_restful_swagger.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String uri = request.getRequestURI();
        // Registrar URIs sospechosas que podrían corresponder a un recurso llamado "."
        if (".".equals(uri) || "/.".equals(uri) || uri.endsWith("/.") || uri.trim().isEmpty()) {
            // usar INFO para que aparezca con la configuración por defecto
            logger.info("Suspicious request URI detected: '{}', query='{}'", uri, request.getQueryString());
        } else {
            logger.info("Request URI: {}", uri);
        }

        filterChain.doFilter(request, response);
    }
}