package ma.fstg.security.service;

import ma.fstg.security.entity.SystemUser;
import ma.fstg.security.repository.SystemUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * SERVICE: LoginAttemptService
 * DESCRIPTION: Gère les tentatives de connexion et le verrouillage intelligent
 *
 * Fonctionnalités:
 * - Détection des tentatives échouées
 * - Verrouillage progressif (1 min, 5 min, 30 min, 2h)
 * - Réinitialisation après succès
 */
@Service
public class LoginAttemptService {

    private final SystemUserRepository userRepository;

    public LoginAttemptService(SystemUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Traite une tentative de connexion échouée
     * Calcule le délai de verrouillage basé sur le nombre de tentatives
     */
    @Transactional
    public void handleFailedLogin(String username) {
        SystemUser user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            user.incrementFailedAttempts();

            int attempts = user.getFailedAttempts();
            int lockMinutes = calculateLockDuration(attempts);

            if (lockMinutes > 0) {
                user.lockAccount(lockMinutes);
                userRepository.save(user);
            } else {
                userRepository.save(user);
            }
        }
    }

    /**
     * Calcule la durée de verrouillage selon le nombre de tentatives
     * Politique progressive:
     * - 3 tentatives: 1 minute
     * - 4 tentatives: 5 minutes
     * - 5 tentatives: 30 minutes
     * - 6+ tentatives: 2 heures
     */
    private int calculateLockDuration(int attempts) {
        if (attempts >= 6) return 120;  // 2 heures
        if (attempts == 5) return 30;    // 30 minutes
        if (attempts == 4) return 5;     // 5 minutes
        if (attempts == 3) return 1;     // 1 minute
        return 0;                         // Pas de verrouillage
    }

    /**
     * Traite une connexion réussie
     */
    @Transactional
    public void handleSuccessfulLogin(String username, String clientIp) {
        SystemUser user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            user.resetFailedAttempts();
            user.unlockAccount();
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(clientIp);
            userRepository.save(user);
        }
    }
}