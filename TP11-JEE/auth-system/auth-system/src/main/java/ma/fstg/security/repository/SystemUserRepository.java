package ma.fstg.security.repository;

import ma.fstg.security.entity.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SystemUserRepository extends JpaRepository<SystemUser, Long> {

    /**
     * Recherche par nom d'utilisateur
     */
    Optional<SystemUser> findByUsername(String username);

    /**
     * Recherche par email
     */
    Optional<SystemUser> findByEmail(String email);

    /**
     * Vérifie l'existence d'un nom d'utilisateur
     */
    boolean existsByUsername(String username);

    /**
     * Vérifie l'existence d'un email
     */
    boolean existsByEmail(String email);

    /**
     * Met à jour la date et l'IP de dernière connexion
     */
    @Modifying
    @Transactional
    @Query("UPDATE SystemUser u SET u.lastLoginTime = :loginTime, u.lastLoginIp = :ip WHERE u.username = :username")
    void updateLastLogin(@Param("username") String username,
                         @Param("loginTime") LocalDateTime loginTime,
                         @Param("ip") String ip);

    /**
     * Incrémente le compteur de tentatives échouées
     */
    @Modifying
    @Transactional
    @Query("UPDATE SystemUser u SET u.failedAttempts = u.failedAttempts + 1 WHERE u.username = :username")
    void incrementFailedAttempts(@Param("username") String username);

    /**
     * Réinitialise le compteur de tentatives
     */
    @Modifying
    @Transactional
    @Query("UPDATE SystemUser u SET u.failedAttempts = 0 WHERE u.username = :username")
    void resetFailedAttempts(@Param("username") String username);

    /**
     * Verrouille un compte
     */
    @Modifying
    @Transactional
    @Query("UPDATE SystemUser u SET u.accountStatus = 'LOCKED', u.lockedUntil = :lockedUntil WHERE u.username = :username")
    void lockAccount(@Param("username") String username, @Param("lockedUntil") LocalDateTime lockedUntil);
}