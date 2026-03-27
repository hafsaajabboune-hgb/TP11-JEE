package ma.fstg.security.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;

/**
 * ENTITE: UserPrivilege
 * DESCRIPTION: Représente un privilège ou rôle dans le système
 * Cette entité implémente GrantedAuthority pour l'intégration avec Spring Security
 */
@Entity
@Table(name = "user_privileges")
public class UserPrivilege implements GrantedAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "privilege_id")
    private Long id;

    @Column(name = "privilege_code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "privilege_name", nullable = false, length = 100)
    private String name;

    @Column(name = "privilege_description", length = 255)
    private String description;

    @Column(name = "privilege_level")
    private Integer level;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    /**
     * Constructeur par défaut requis par JPA
     */
    public UserPrivilege() {}

    /**
     * Constructeur principal pour la création des privilèges
     */
    public UserPrivilege(String code, String name, String description, Integer level) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.level = level;
    }

    /**
     * Retourne le code du privilège pour Spring Security
     */
    @Override
    public String getAuthority() {
        return code;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
}