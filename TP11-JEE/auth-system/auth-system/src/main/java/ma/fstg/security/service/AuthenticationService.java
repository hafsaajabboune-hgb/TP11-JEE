package ma.fstg.security.service;

import ma.fstg.security.entity.SystemUser;
import ma.fstg.security.repository.SystemUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

/**
 * SERVICE: AuthenticationService
 * DESCRIPTION: Service principal d'authentification chargé par Spring Security
 *
 * Cette classe implémente UserDetailsService et est appelée automatiquement
 * à chaque tentative de connexion
 */
@Service
public class AuthenticationService implements UserDetailsService {

    private final SystemUserRepository userRepository;

    public AuthenticationService(SystemUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        System.out.println("=== TENTATIVE D'AUTHENTIFICATION ===");
        System.out.println("Recherche de l'utilisateur: " + username);

        // Recherche par nom d'utilisateur ou par email
        SystemUser user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> {
                    System.out.println("ERREUR: Utilisateur non trouvé: " + username);
                    return new UsernameNotFoundException("Nom d'utilisateur ou email incorrect");
                });

        System.out.println("Utilisateur trouvé: " + user.getUsername());
        System.out.println("Statut du compte: " + user.getAccountStatus());
        System.out.println("Tentatives échouées: " + user.getFailedAttempts());

        // Vérification du verrouillage
        if (user.isAccountLocked()) {
            System.out.println("ERREUR: Compte verrouillé jusqu'au: " + user.getLockedUntil());
            throw new UsernameNotFoundException("Compte temporairement verrouillé");
        }

        // Vérification de l'état du compte
        if (!user.isEnabled()) {
            System.out.println("ERREUR: Compte désactivé");
            throw new UsernameNotFoundException("Compte désactivé");
        }

        if (!user.isAccountNonExpired()) {
            System.out.println("ERREUR: Compte expiré");
            throw new UsernameNotFoundException("Compte expiré");
        }

        System.out.println("Authentification réussie pour: " + username);
        System.out.println("====================================");

        // Construction de l'objet UserDetails pour Spring Security
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                user.isAccountNonExpired(),
                user.isCredentialsNonExpired(),
                user.isAccountNonLocked(),
                user.getPrivileges().stream()
                        .map(privilege -> new SimpleGrantedAuthority(privilege.getCode()))
                        .collect(Collectors.toList())
        );
    }
}