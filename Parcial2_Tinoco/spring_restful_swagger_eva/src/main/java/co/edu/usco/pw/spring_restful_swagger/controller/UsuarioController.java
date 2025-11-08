package co.edu.usco.pw.spring_restful_swagger.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.repository.RolRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UsuarioController(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Admins y usuarios pueden listar usuarios (solo lectura)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE')")
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Usuario crearUsuario(@RequestBody Usuario usuario) {
        // Codificar contraseña
        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        // Asignar roles por nombre si es necesario
        Set<Rol> roles = usuario.getRoles().stream()
                .map(rol -> rolRepository.findByNombre(rol.getNombre())
                        .orElseGet(() -> {
                            Rol nuevoRol = new Rol(null, rol.getNombre());
                            return rolRepository.save(nuevoRol);
                        }))
                .collect(Collectors.toSet());

        usuario.setRoles(roles);
        return usuarioRepository.save(usuario);
    }

    // Leer un usuario — accesible por admin o el propio usuario
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE')")
    public ResponseEntity<Usuario> obtenerUsuario(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(u -> ResponseEntity.ok(u))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Actualizar usuario — solo admin
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        return usuarioRepository.findById(id).map(existing -> {
            existing.setUsername(usuario.getUsername());
            existing.setEmail(usuario.getEmail());
            // Actualizar contraseña solo si se proporciona
            if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
                existing.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
            // Actualizar roles si se proporcionan
            if (usuario.getRoles() != null && !usuario.getRoles().isEmpty()) {
                Set<Rol> roles = usuario.getRoles().stream()
                        .map(rol -> rolRepository.findByNombre(rol.getNombre())
                                .orElseGet(() -> {
                                    Rol nuevoRol = new Rol(null, rol.getNombre());
                                    return rolRepository.save(nuevoRol);
                                }))
                        .collect(Collectors.toSet());
                existing.setRoles(roles);
            }
            Usuario saved = usuarioRepository.save(existing);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Eliminar usuario - Solo admin
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        return usuarioRepository.findById(id).map(u -> {
            usuarioRepository.deleteById(id);
            return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}