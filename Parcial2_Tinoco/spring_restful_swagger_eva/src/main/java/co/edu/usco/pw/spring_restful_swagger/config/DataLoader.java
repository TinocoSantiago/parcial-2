package co.edu.usco.pw.spring_restful_swagger.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Set;
import java.util.stream.Collectors;

import co.edu.usco.pw.spring_restful_swagger.repository.RolRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.VehicleTypeRepository;
import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.model.VehicleType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private VehicleTypeRepository vehicleTypeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.debug("DataLoader: comprobando roles y usuarios");

        Rol adminRole = rolRepository.findByNombre("ROLE_ADMINISTRADOR").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_ADMINISTRADOR");
            return rolRepository.save(r);
        });

        Rol acomodadorRole = rolRepository.findByNombre("ROLE_ACOMODADOR").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_ACOMODADOR");
            return rolRepository.save(r);
        });

        Rol clienteRole = rolRepository.findByNombre("ROLE_CLIENTE").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_CLIENTE");
            return rolRepository.save(r);
        });

        // Crear tipos de vehículo si no existen
        if (vehicleTypeRepository.count() == 0) {
            vehicleTypeRepository.save(new VehicleType("Carro"));
            vehicleTypeRepository.save(new VehicleType("Moto"));
            vehicleTypeRepository.save(new VehicleType("Camion"));
            logger.info("Tipos de vehículo iniciales creados");
        }

        // Administrador
        String adminUsername = "admin";
        String adminEmail = "admin@example.com";
        String adminRawPassword = "admin123";

        Usuario admin = usuarioRepository.findByUsername(adminUsername).orElse(null);
        if (admin == null) {
            admin = new Usuario();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminRawPassword));
            admin.setRoles(Set.of(adminRole, acomodadorRole, clienteRole));
            usuarioRepository.save(admin);
            logger.info("Usuario admin creado: {} (email: {})", admin.getUsername(), admin.getEmail());
        } else {
            boolean needsUpdate = admin.getEmail() == null || admin.getEmail().isBlank() || !isBcrypt(admin.getPassword());
            if (needsUpdate) {
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminRawPassword));
                admin.setRoles(Set.of(adminRole, acomodadorRole, clienteRole));
                usuarioRepository.save(admin);
                logger.info("Usuario admin existente actualizado (email/password)");
            } else {
                // Ensure roles include the new roles even if user already existed
                Set<String> existing = admin.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet());
                boolean rolesMatch = existing.contains("ROLE_ADMINISTRADOR") && existing.contains("ROLE_ACOMODADOR") && existing.contains("ROLE_CLIENTE");
                if (!rolesMatch) {
                    admin.setRoles(Set.of(adminRole, acomodadorRole, clienteRole));
                    usuarioRepository.save(admin);
                    logger.info("Usuario admin existente actualizado: se asignaron roles nuevos");
                } else {
                    logger.debug("Usuario admin existente y con password BCrypt: {}", admin.getUsername());
                }
            }
        }

        // Acomodador
        String acomUsername = "acomodador";
        String acomEmail = "acomodador@example.com";
        String acomRawPassword = "acom123";

        Usuario acomodador = usuarioRepository.findByUsername(acomUsername).orElse(null);
        if (acomodador == null) {
            acomodador = new Usuario();
            acomodador.setUsername(acomUsername);
            acomodador.setEmail(acomEmail);
            acomodador.setPassword(passwordEncoder.encode(acomRawPassword));
            acomodador.setRoles(Set.of(acomodadorRole));
            usuarioRepository.save(acomodador);
            logger.info("Usuario acomodador creado: {} (email: {})", acomodador.getUsername(), acomodador.getEmail());
        } else {
            boolean needsUpdate = acomodador.getEmail() == null || acomodador.getEmail().isBlank() || !isBcrypt(acomodador.getPassword());
            if (needsUpdate) {
                acomodador.setEmail(acomEmail);
                acomodador.setPassword(passwordEncoder.encode(acomRawPassword));
                acomodador.setRoles(Set.of(acomodadorRole));
                usuarioRepository.save(acomodador);
                logger.info("Usuario acomodador existente actualizado (email/password)");
            } else {
                // Ensure acomodador role exists
                Set<String> existing = acomodador.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet());
                if (!existing.contains("ROLE_ACOMODADOR")) {
                    acomodador.setRoles(Set.of(acomodadorRole));
                    usuarioRepository.save(acomodador);
                    logger.info("Usuario acomodador existente actualizado: se asignó ROLE_ACOMODADOR");
                } else {
                    logger.debug("Usuario acomodador existente y con password BCrypt: {}", acomodador.getUsername());
                }
            }
        }

        // Cliente
        String clientUsername = "cliente";
        String clientEmail = "cliente@example.com";
        String clientRawPassword = "cliente123";

        Usuario cliente = usuarioRepository.findByUsername(clientUsername).orElse(null);
        if (cliente == null) {
            cliente = new Usuario();
            cliente.setUsername(clientUsername);
            cliente.setEmail(clientEmail);
            cliente.setPassword(passwordEncoder.encode(clientRawPassword));
            cliente.setRoles(Set.of(clienteRole));
            usuarioRepository.save(cliente);
            logger.info("Usuario cliente creado: {} (email: {})", cliente.getUsername(), cliente.getEmail());
        } else {
            boolean needsUpdate = cliente.getEmail() == null || cliente.getEmail().isBlank() || !isBcrypt(cliente.getPassword());
            if (needsUpdate) {
                cliente.setEmail(clientEmail);
                cliente.setPassword(passwordEncoder.encode(clientRawPassword));
                cliente.setRoles(Set.of(clienteRole));
                usuarioRepository.save(cliente);
                logger.info("Usuario cliente existente actualizado (email/password)");
            } else {
                // Ensure cliente role exists
                Set<String> existing = cliente.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet());
                if (!existing.contains("ROLE_CLIENTE")) {
                    cliente.setRoles(Set.of(clienteRole));
                    usuarioRepository.save(cliente);
                    logger.info("Usuario cliente existente actualizado: se asignó ROLE_CLIENTE");
                } else {
                    logger.debug("Usuario cliente existente y con password BCrypt: {}", cliente.getUsername());
                }
            }
        }
    }

    private boolean isBcrypt(String password) {
        if (password == null) return false;
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }
}