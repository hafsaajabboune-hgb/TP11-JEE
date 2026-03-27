package ma.fstg.security.config;

import ma.fstg.security.entity.SystemUser;
import ma.fstg.security.entity.UserPrivilege;
import ma.fstg.security.repository.SystemUserRepository;
import ma.fstg.security.repository.UserPrivilegeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserPrivilegeRepository privilegeRepository;
    private final SystemUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserPrivilegeRepository privilegeRepository,
                           SystemUserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.privilegeRepository = privilegeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        System.out.println("");
        System.out.println("================================================");
        System.out.println("INITIALISATION DES DONNEES DE DEMONSTRATION");
        System.out.println("================================================");

        // Etape 1: Creation des privileges
        if (privilegeRepository.count() == 0) {
            createDefaultPrivileges();
        } else {
            System.out.println("Les privileges existent deja: " + privilegeRepository.count());
        }

        // Etape 2: Creation des utilisateurs
        if (userRepository.count() == 0) {
            createDefaultUsers();
        } else {
            System.out.println("Les utilisateurs existent deja: " + userRepository.count());
        }

        System.out.println("================================================");
        System.out.println("INITIALISATION TERMINEE");
        System.out.println("================================================");
        System.out.println("");
    }

    private void createDefaultPrivileges() {
        List<UserPrivilege> privileges = Arrays.asList(
                new UserPrivilege("ROLE_ADMIN", "Administrateur", "Acces complet", 100),
                new UserPrivilege("ROLE_MANAGER", "Gestionnaire", "Gestion utilisateurs", 75),
                new UserPrivilege("ROLE_USER", "Utilisateur", "Acces basique", 50),
                new UserPrivilege("ROLE_GUEST", "Invite", "Acces limite", 25)
        );

        privileges.get(2).setIsDefault(true);
        privilegeRepository.saveAll(privileges);
        System.out.println("✓ Privileges crees: " + privileges.size());
    }

    private void createDefaultUsers() {

        // Recuperation des privileges
        UserPrivilege adminRole = privilegeRepository.findByCode("ROLE_ADMIN").orElseThrow();
        UserPrivilege managerRole = privilegeRepository.findByCode("ROLE_MANAGER").orElseThrow();
        UserPrivilege userRole = privilegeRepository.findByCode("ROLE_USER").orElseThrow();

        // ========================================
        // COMPTE 1: HAFSA AJAB
        // ========================================
        SystemUser hafsaAjab = new SystemUser();
        hafsaAjab.setUsername("hafsa.ajab");
        hafsaAjab.setEmail("hafsa.ajab@example.com");
        hafsaAjab.setPassword(passwordEncoder.encode("1234"));
        hafsaAjab.setFullName("Hafsa Ajab");
        hafsaAjab.setAccountStatus("ACTIVE");
        hafsaAjab.setPrivileges(Arrays.asList(userRole));

        // ========================================
        // COMPTE 2: FAIMA ZAHRA HASSOU
        // ========================================
        SystemUser faimaZahraHassou = new SystemUser();
        faimaZahraHassou.setUsername("faimazahra.hassou");
        faimaZahraHassou.setEmail("faimazahra.hassou@example.com");
        faimaZahraHassou.setPassword(passwordEncoder.encode("1234"));
        faimaZahraHassou.setFullName("Faima Zahra Hassou");
        faimaZahraHassou.setAccountStatus("ACTIVE");
        faimaZahraHassou.setPrivileges(Arrays.asList(userRole));

        // ========================================
        // COMPTE 3: ADMINISTRATEUR
        // ========================================
        SystemUser admin = new SystemUser();
        admin.setUsername("admin");
        admin.setEmail("admin@system.com");
        admin.setPassword(passwordEncoder.encode("Admin2024!"));
        admin.setFullName("Administrateur Systeme");
        admin.setAccountStatus("ACTIVE");
        admin.setPrivileges(Arrays.asList(adminRole, managerRole, userRole));

        // ========================================
        // COMPTE 4: GESTIONNAIRE (optionnel)
        // ========================================
        SystemUser manager = new SystemUser();
        manager.setUsername("manager");
        manager.setEmail("manager@system.com");
        manager.setPassword(passwordEncoder.encode("Manager2024!"));
        manager.setFullName("Gestionnaire Systeme");
        manager.setAccountStatus("ACTIVE");
        manager.setPrivileges(Arrays.asList(managerRole, userRole));

        // ========================================
        // SAUVEGARDE DES UTILISATEURS
        // ========================================
        userRepository.saveAll(Arrays.asList(hafsaAjab, faimaZahraHassou, admin, manager));

        System.out.println("✓ Utilisateurs crees: 4");
        System.out.println("  - hafsa.ajab / 1234 (ROLE_USER)");
        System.out.println("  - faimazahra.hassou / 1234 (ROLE_USER)");
        System.out.println("  - admin / Admin2024! (ROLE_ADMIN, ROLE_MANAGER, ROLE_USER)");
        System.out.println("  - manager / Manager2024! (ROLE_MANAGER, ROLE_USER)");
    }
}