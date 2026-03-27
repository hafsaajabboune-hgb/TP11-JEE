package ma.fstg.security.config;

import ma.fstg.security.service.AuthenticationService;
import ma.fstg.security.service.LoginAttemptService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * CONFIGURATION: SecurityConfiguration
 * DESCRIPTION: Configuration principale de la sécurité de l'application
 *
 * Définit:
 * - Les règles d'authentification et d'autorisation
 * - La gestion des sessions
 * - Le comportement après login/logout
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {

    private final AuthenticationService authenticationService;
    private final LoginAttemptService loginAttemptService;

    public SecurityConfiguration(AuthenticationService authenticationService,
                                 LoginAttemptService loginAttemptService) {
        this.authenticationService = authenticationService;
        this.loginAttemptService = loginAttemptService;
    }

    /**
     * Encodeur de mots de passe avec BCrypt
     * Algorithme de hachage sécurisé avec salt automatique
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Fournisseur d'authentification
     * Lie le service d'authentification à l'encodeur de mots de passe
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authenticationService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Gestionnaire de succès d'authentification
     */
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String username = authentication.getName();
            String clientIp = request.getRemoteAddr();

            // Enregistrer la connexion réussie
            loginAttemptService.handleSuccessfulLogin(username, clientIp);

            // Rediriger vers le tableau de bord
            response.sendRedirect("/dashboard");
        };
    }

    /**
     * Gestionnaire d'échec d'authentification
     */
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            String username = request.getParameter("username");

            if (username != null && !username.isEmpty()) {
                loginAttemptService.handleFailedLogin(username);
            }

            response.sendRedirect("/login?error=true");
        };
    }

    /**
     * Gestionnaire de déconnexion
     */
    @Bean
    public LogoutSuccessHandler logoutSuccessHandler() {
        return (request, response, authentication) -> {
            request.getSession().invalidate();
            response.sendRedirect("/login?logout=true");
        };
    }

    /**
     * Registre des sessions pour suivre les utilisateurs connectés
     */
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    /**
     * Publie les événements de session (expiration, création)
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * Chaîne de filtres de sécurité principale
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Désactiver CSRF pour faciliter le développement
                .csrf(csrf -> csrf.disable())

                // Gestion des sessions
                .sessionManagement(session -> session
                        .maximumSessions(2)  // Maximum 2 sessions simultanées
                        .maxSessionsPreventsLogin(false)
                        .expiredUrl("/login?expired=true")
                        .sessionRegistry(sessionRegistry())
                )

                // Règles d'autorisation
                .authorizeHttpRequests(auth -> auth
                        // Pages publiques
                        .requestMatchers("/", "/home", "/login", "/register",
                                "/forgot-password", "/reset-password/**",
                                "/css/**", "/js/**", "/images/**").permitAll()

                        // Pages d'administration
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/manager/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_MANAGER")

                        // Pages utilisateur
                        .requestMatchers("/user/**", "/profile/**").authenticated()

                        // Toute autre requête nécessite authentification
                        .anyRequest().authenticated()
                )

                // Formulaire de connexion
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/authenticate")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler())
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                )

                // Déconnexion
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(logoutSuccessHandler())
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                // Remember Me (se souvenir de moi)
                .rememberMe(remember -> remember
                        .key("secureSphereSecretKey2024")
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(604800)  // 7 jours
                        .userDetailsService(authenticationService)
                )

                // Page d'accès refusé
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }
}