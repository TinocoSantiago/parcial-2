package co.edu.usco.pw.spring_restful_swagger.config;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;

// NOTA: Se quitó @Component para evitar el auto-registro. Mantener para depuración o registro manual.
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationProvider.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String identifier = authentication.getName();
        String rawPassword = (authentication.getCredentials() == null) ? "" : authentication.getCredentials().toString();

        logger.debug("CustomAuthenticationProvider: intento de autenticación para identifier='{}'", identifier);

        Usuario user = usuarioRepository.findByUsername(identifier)
                .or(() -> usuarioRepository.findByEmail(identifier))
                .orElseThrow(() -> {
                    logger.warn("CustomAuthenticationProvider: usuario no encontrado para identifier='{}'", identifier);
                    return new BadCredentialsException("Credenciales inválidas");
                });

        boolean matches = passwordEncoder.matches(rawPassword, user.getPassword());

        logger.debug("CustomAuthenticationProvider: usuario='{}', email='{}', passwordMatches={}", user.getUsername(), user.getEmail(), matches);

        if (!matches) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        var authorities = user.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority(r.getNombre()))
                .collect(Collectors.toList());

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(user.getUsername(), null, authorities);
        token.setDetails(user);
        return token;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}