package co.edu.usco.pw.spring_restful_swagger.service;

import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final UsuarioRepository usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Soporta login por username o email
        logger.debug("loadUserByUsername: buscando usuario por '{}'", username);
        Usuario usuario = usuarioRepository.findByEmailOrUsername(username, username)
                .orElseThrow(() -> {
                    logger.warn("Usuario no encontrado para '{}'", username);
                    return new UsernameNotFoundException("Usuario no encontrado: " + username);
                });

        String[] roles = usuario.getRoles().stream()
                           .map(r -> r.getNombre().replace("ROLE_", ""))
                           .toArray(String[]::new);

        logger.debug("Usuario encontrado: {} (email: {}), roles={}", usuario.getUsername(), usuario.getEmail(), (Object)roles);

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .roles(roles)
                .build();
    }
}