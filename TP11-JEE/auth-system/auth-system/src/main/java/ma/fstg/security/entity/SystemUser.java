package ma.fstg.security.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

/**
 * ENTITE: SystemUser
 * DESCRIPTION: Représente un utilisateur du système avec ses informations complètes
 * Implémente UserDetails pour l'intégration avec Spring Security
 */
@Entity
@Table(name = "system_users")
public class SystemUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String password;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "account_status")
    private String accountStatus = "ACTIVE";  // ACTIVE, LOCKED, DISABLED, EXPIRED

    @Column(name = "account_locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "failed_attempts")
    private Integer failedAttempts = 0;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @Column(name = "last_login_ip")
    private String lastLoginIp;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "security_question")
    private String securityQuestion;

    @Column(name = "security_answer")
    private String securityAnswer;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_privilege_mapping",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "privilege_id")
    )
    private Collection<UserPrivilege> privileges = new ArrayList<>();

    /**
     * Constructeur par défaut
     */
    public SystemUser() {}

    /**
     * Constructeur pour inscription
     */
    public SystemUser(String username, String email, String password, String fullName) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.passwordChangedAt = LocalDateTime.now();
    }

    /**
     * Vérifie si le compte est verrouillé
     */
    public boolean isAccountLocked() {
        if (lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now())) {
            return true;
        }
        return false;
    }

    /**
     * Verrouille le compte pour une durée donnée
     */
    public void lockAccount(int minutes) {
        this.accountStatus = "LOCKED";
        this.lockedUntil = LocalDateTime.now().plusMinutes(minutes);
    }

    /**
     * Déverrouille le compte
     */
    public void unlockAccount() {
        this.accountStatus = "ACTIVE";
        this.lockedUntil = null;
        this.failedAttempts = 0;
    }

    /**
     * Incrémente le compteur de tentatives échouées
     */
    public void incrementFailedAttempts() {
        this.failedAttempts++;
    }

    /**
     * Réinitialise le compteur de tentatives
     */
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }

    // ========================================
    // MÉTHODES DE L'INTERFACE UserDetails
    // ========================================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return privileges;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return !"EXPIRED".equals(accountStatus);
    }

    @Override
    public boolean isAccountNonLocked() {
        return !isAccountLocked() && !"LOCKED".equals(accountStatus);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        // Le mot de passe expire après 90 jours
        if (passwordChangedAt != null) {
            return passwordChangedAt.plusDays(90).isAfter(LocalDateTime.now());
        }
        return true;
    }

    @Override
    public boolean isEnabled() {
        return "ACTIVE".equals(accountStatus);
    }

    // ========================================
    // GETTERS ET SETTERS
    // ========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
        this.passwordChangedAt = LocalDateTime.now();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public Integer getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(Integer failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public LocalDateTime getPasswordChangedAt() {
        return passwordChangedAt;
    }

    public void setPasswordChangedAt(LocalDateTime passwordChangedAt) {
        this.passwordChangedAt = passwordChangedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }

    public Collection<UserPrivilege> getPrivileges() {
        return privileges;
    }

    public void setPrivileges(Collection<UserPrivilege> privileges) {
        this.privileges = privileges;
    }
}