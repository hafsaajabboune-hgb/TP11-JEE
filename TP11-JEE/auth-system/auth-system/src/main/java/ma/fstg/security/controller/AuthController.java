package ma.fstg.security.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CONTROLLER: AuthController
 * DESCRIPTION: Controleur principal pour la gestion de l'authentification et de la navigation
 *
 * Ce controleur gere toutes les routes liees a l'authentification et aux pages principales
 * Il utilise Thymeleaf pour le rendu des vues HTML
 *
 * PRINCIPALES FONCTIONNALITES:
 * - Affichage du formulaire de connexion
 * - Gestion des messages d'erreur et de succes
 * - Redirection vers les pages protegees
 * - Gestion des acces administrateur
 *
 * AUTHOR: Etudiant
 * DATE: Mars 2026
 */
@Controller
public class AuthController {

    /**
     * METHODE: showLoginPage
     * DESCRIPTION: Affiche la page de connexion du systeme
     *
     * Cette methode gere l'affichage du formulaire de connexion ainsi que
     * les differents messages (erreur, succes, expiration de session)
     *
     * URL: /login
     * METHODE HTTP: GET
     * ACCES: Public (tout le monde peut acceder)
     *
     * @param error Parametre optionnel - present en cas d'erreur de connexion
     * @param logout Parametre optionnel - present apres une deconnexion reussie
     * @param expired Parametre optionnel - present quand la session a expire
     * @param model Modele Spring pour transmettre les donnees a la vue Thymeleaf
     * @return Le nom du fichier HTML a afficher (login.html)
     */
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "error", required = false) String error,
                                @RequestParam(value = "logout", required = false) String logout,
                                @RequestParam(value = "expired", required = false) String expired,
                                Model model) {

        // ========================================
        // GESTION DES MESSAGES D'ERREUR DE CONNEXION
        // ========================================
        // Ce bloc s'execute quand l'utilisateur a saisi des identifiants incorrects
        // Spring Security ajoute automatiquement le parametre "error" dans l'URL
        if (error != null) {
            model.addAttribute("errorMessage", "Nom d'utilisateur ou mot de passe incorrect");
            System.out.println("DEBUG: Erreur de connexion - identifiants invalides");
        }

        // ========================================
        // GESTION DU MESSAGE DE DECONNEXION
        // ========================================
        // Ce bloc s'execute quand l'utilisateur vient de se deconnecter avec succes
        // Spring Security ajoute automatiquement le parametre "logout" dans l'URL
        if (logout != null) {
            model.addAttribute("successMessage", "Vous avez ete deconnecte avec succes");
            System.out.println("DEBUG: Deconnexion reussie");
        }

        // ========================================
        // GESTION DE L'EXPIRATION DE SESSION
        // ========================================
        // Ce bloc s'execute quand la session de l'utilisateur a expire
        // L'utilisateur doit se reconnecter pour continuer
        if (expired != null) {
            model.addAttribute("warningMessage", "Votre session a expire, veuillez vous reconnecter");
            System.out.println("DEBUG: Session expiree - reconnexion requise");
        }

        // Retourne le nom du template Thymeleaf (fichier login.html dans templates/)
        return "login";
    }

    /**
     * METHODE: home
     * DESCRIPTION: Affiche la page d'accueil publique du systeme
     *
     * Cette page est accessible a tous les visiteurs, meme non authentifies
     * Elle presente les fonctionnalites principales du systeme
     *
     * URL: /
     * METHODE HTTP: GET
     * ACCES: Public (tout le monde peut acceder)
     *
     * @return Le nom du fichier HTML a afficher (home.html)
     */
    @GetMapping("/")
    public String home() {
        System.out.println("DEBUG: Acces a la page d'accueil publique");
        return "home";
    }

    /**
     * METHODE: dashboard
     * DESCRIPTION: Affiche le tableau de bord principal de l'utilisateur
     *
     * Cette page est le point d'entree principal apres une connexion reussie
     * Elle affiche les informations de l'utilisateur et les statistiques
     *
     * URL: /dashboard
     * METHODE HTTP: GET
     * ACCES: Protege (utilisateur doit etre authentifie)
     *
     * @param model Modele Spring pour transmettre les donnees a la vue
     * @return Le nom du fichier HTML a afficher (dashboard.html)
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Ajout du titre de la page pour le template
        model.addAttribute("pageTitle", "Tableau de Bord");

        // Ajout d'un message de bienvenue personnalise
        model.addAttribute("welcomeMessage", "Bienvenue sur votre espace securise");

        System.out.println("DEBUG: Affichage du tableau de bord utilisateur");
        return "dashboard";
    }

    /**
     * METHODE: profile
     * DESCRIPTION: Affiche la page de profil de l'utilisateur connecte
     *
     * Cette page affiche les informations personnelles de l'utilisateur
     * Elle permet de visualiser les details du compte
     *
     * URL: /profile
     * METHODE HTTP: GET
     * ACCES: Protege (utilisateur doit etre authentifie)
     *
     * @param model Modele Spring pour transmettre les donnees a la vue
     * @return Le nom du fichier HTML a afficher (profile.html)
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        // Ajout du titre de la page
        model.addAttribute("pageTitle", "Mon Profil");

        System.out.println("DEBUG: Affichage de la page de profil utilisateur");
        return "profile";
    }

    /**
     * METHODE: settings
     * DESCRIPTION: Affiche la page des parametres du compte
     *
     * Cette page permet a l'utilisateur de modifier ses preferences
     * et de changer son mot de passe
     *
     * URL: /settings
     * METHODE HTTP: GET
     * ACCES: Protege (utilisateur doit etre authentifie)
     *
     * @param model Modele Spring pour transmettre les donnees a la vue
     * @return Le nom du fichier HTML a afficher (settings.html)
     */
    @GetMapping("/settings")
    public String settings(Model model) {
        // Ajout du titre de la page
        model.addAttribute("pageTitle", "Parametres");

        System.out.println("DEBUG: Affichage de la page des parametres");
        return "settings";
    }

    /**
     * METHODE: adminUsers
     * DESCRIPTION: Affiche la page d'administration des utilisateurs
     *
     * Cette page permet aux administrateurs de gerer tous les comptes
     * du systeme (creation, modification, suppression, verrouillage)
     *
     * URL: /admin/users
     * METHODE HTTP: GET
     * ACCES: Restreint (utilisateur doit avoir le role ADMIN)
     * La securite est assuree par Spring Security via la configuration
     *
     * @param model Modele Spring pour transmettre les donnees a la vue
     * @return Le nom du fichier HTML a afficher (admin/users.html)
     */
    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        // Ajout du titre de la page
        model.addAttribute("pageTitle", "Gestion des utilisateurs");

        // Message de bienvenue pour l'administrateur
        model.addAttribute("adminMessage", "Bienvenue dans l'espace d'administration");

        System.out.println("DEBUG: Acces a la page d'administration des utilisateurs (ROLE_ADMIN requis)");
        return "admin/users";
    }

    /**
     * METHODE: accessDenied
     * DESCRIPTION: Affiche la page d'acces refuse
     *
     * Cette page s'affiche lorsqu'un utilisateur tente d'acceder a une
     * ressource pour laquelle il n'a pas les droits necessaires
     *
     * URL: /access-denied
     * METHODE HTTP: GET
     * ACCES: Public (mais s'affiche apres une tentative d'acces non autorise)
     *
     * @param model Modele Spring pour transmettre le message d'erreur
     * @return Le nom du fichier HTML a afficher (access-denied.html)
     */
    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        // Ajout du message d'erreur
        model.addAttribute("errorMessage", "Vous n'avez pas les droits necessaires pour acceder a cette page");

        System.out.println("WARNING: Tentative d'acces non autorise - affichage de la page d'erreur 403");
        return "access-denied";
    }
}