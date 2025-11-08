package co.edu.usco.pw.spring_restful_swagger.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import co.edu.usco.pw.spring_restful_swagger.service.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationSuccessHandler successHandler) throws Exception {
        http
            // Habilitar CSRF por defecto para que ${_csrf} esté disponible en plantillas
            .authorizeHttpRequests(auth -> auth
                // permitir recursos estáticos, login y swagger
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/login", "/auth/**", "/error", "/403", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // páginas por rol
                .requestMatchers("/admin/**", "/admin").hasRole("ADMINISTRADOR")
                .requestMatchers("/acomodador/**", "/acomodador").hasRole("ACOMODADOR")
                .requestMatchers("/user/**", "/user").hasRole("CLIENTE")
                // API: permitir GET a todos los roles, POST/DELETE require administrador, PATCH ubicacion permite acomodador
                .requestMatchers(HttpMethod.GET, "/api/vehicles/**").hasAnyRole("ADMINISTRADOR", "ACOMODADOR", "CLIENTE")
                .requestMatchers(HttpMethod.POST, "/api/vehicles/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/vehicles/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PUT, "/api/vehicles/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PATCH, "/api/vehicles/*/ubicacion").hasAnyRole("ADMINISTRADOR", "ACOMODADOR")
                .anyRequest().authenticated())
            // configurar CSRF: deshabilitar CSRF para API REST (clientes programáticos)
            .csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/api/**")))
            // usar página de login personalizada y redirigir según rol tras login exitoso
            .formLogin(form -> form.loginPage("/login").successHandler(successHandler).permitAll())
            // página personalizada de acceso denegado
            .exceptionHandling(ex -> ex.accessDeniedPage("/403"))
            // configurar logout
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())
            .httpBasic(customizer -> {})
            // registrar explícitamente el provider DAO para evitar confusiones
            .authenticationProvider(authenticationProvider());
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }
}