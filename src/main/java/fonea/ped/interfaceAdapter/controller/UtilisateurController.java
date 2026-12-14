package fonea.ped.interfaceAdapter.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.interfaceAdapter.controller.ApiDtos;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.utilisateur.Historique;
import fonea.ped.usecase.utilisateur.HistoriqueEvenement;
import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Module A — Gestion des utilisateurs internes (AdminSystème).
 *
 * <p>Les cas d'usage sont portés par les méthodes de {@link AgentFonea} ; ce
 * contrôleur ne fait que traduire HTTP ↔ domaine, encoder les mots de passe et
 * exposer une vue sans le hash.</p>
 */
@RestController
@RequestMapping("/api/utilisateurs")
@PreAuthorize("hasAuthority('PERM_UTILISATEUR_ATTRIBUER_PROFIL')")
public class UtilisateurController {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;
    private final Historique historique;

    public UtilisateurController(UtilisateurRepository utilisateurs,
                                 PasswordEncoder passwordEncoder,
                                 Historique historique) {
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
        this.historique = historique;
    }

    /** Consulter la liste des utilisateurs internes. */
    @GetMapping
    public List<ApiDtos.UtilisateurVue> lister() {
        return AgentFonea.consulterUtilisateurs(utilisateurs).stream()
                .map(UtilisateurController::vue)
                .toList();
    }

    /** Consulter les détails d'un utilisateur. */
    @GetMapping("/{idUtilisateur}")
    public ApiDtos.UtilisateurVue consulter(@PathVariable String idUtilisateur) {
        return vue(AgentFonea.consulterUtilisateur(utilisateurs, idUtilisateur));
    }

    /** Créer un compte pour un nouvel agent. */
    @PostMapping
    public ApiDtos.UtilisateurVue creer(@RequestBody ApiDtos.CreerUtilisateur corps) {
        if (corps.motDePasse() == null || corps.motDePasse().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        Utilisateur aCreer = new Utilisateur(
                null,
                corps.email(),
                passwordEncoder.encode(corps.motDePasse()),
                corps.telephone(),
                corps.idRole(),
                true);
        return vue(AgentFonea.creerUtilisateur(utilisateurs, aCreer));
    }

    /** Modifier les informations d'un utilisateur ; les champs absents sont conservés. */
    @PutMapping("/{idUtilisateur}")
    public ApiDtos.UtilisateurVue modifier(@PathVariable String idUtilisateur,
                                           @RequestBody ApiDtos.ModifierUtilisateur corps) {
        Utilisateur existant = AgentFonea.consulterUtilisateur(utilisateurs, idUtilisateur);

        String email = (corps.email() == null || corps.email().isBlank())
                ? existant.getEmail() : corps.email();
        String telephone = corps.telephone() == null
                ? existant.getTelephone() : corps.telephone();
        String idRole = (corps.idRole() == null || corps.idRole().isBlank())
                ? existant.getIdRole() : corps.idRole();
        String motDePasse = (corps.motDePasse() == null || corps.motDePasse().isBlank())
                ? existant.getPassword()
                : passwordEncoder.encode(corps.motDePasse());
        boolean actif = corps.actif() == null ? existant.isActif() : corps.actif();

        Utilisateur aEnregistrer = new Utilisateur(
                idUtilisateur, email, motDePasse, telephone, idRole, actif);
        Utilisateur resultat = AgentFonea.modifierUtilisateur(utilisateurs, aEnregistrer);
        if (!java.util.Objects.equals(existant.getIdRole(), resultat.getIdRole())) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            historique.enregistrer(new HistoriqueEvenement(null, "MODIFICATION_AFFECTATION_ROLE",
                    "AFFECTATION", idUtilisateur,
                    auth == null ? null : auth.getName(),
                    "Rôle modifié de " + existant.getIdRole() + " à " + resultat.getIdRole(),
                    LocalDateTime.now()));
        }
        return vue(resultat);
    }

    /** Activer un compte. */
    @PostMapping("/{idUtilisateur}/activer")
    public ApiDtos.UtilisateurVue activer(@PathVariable String idUtilisateur) {
        return vue(AgentFonea.activerUtilisateur(utilisateurs, idUtilisateur));
    }

    /** Désactiver un compte. */
    @PostMapping("/{idUtilisateur}/desactiver")
    public ApiDtos.UtilisateurVue desactiver(@PathVariable String idUtilisateur) {
        return vue(AgentFonea.desactiverUtilisateur(utilisateurs, idUtilisateur));
    }

    /** Réinitialiser le mot de passe d'un utilisateur. */
    @PostMapping("/{idUtilisateur}/mot-de-passe")
    public ApiDtos.UtilisateurVue reinitialiserMotDePasse(
            @PathVariable String idUtilisateur,
            @RequestBody ApiDtos.ReinitialiserMotDePasse corps) {
        if (corps.nouveauMotDePasse() == null || corps.nouveauMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Le nouveau mot de passe est obligatoire.");
        }
        return vue(AgentFonea.reinitialiserMotDePasse(
                utilisateurs, idUtilisateur,
                passwordEncoder.encode(corps.nouveauMotDePasse())));
    }

    /** Consulter l'état d'un compte. */
    @GetMapping("/{idUtilisateur}/statut")
    public ApiDtos.StatutCompteVue statut(@PathVariable String idUtilisateur) {
        return new ApiDtos.StatutCompteVue(
                idUtilisateur,
                AgentFonea.consulterStatutCompte(utilisateurs, idUtilisateur));
    }

    /** Afficher les utilisateurs associés à un rôle. */
    @GetMapping("/role/{idRole}")
    public List<ApiDtos.UtilisateurVue> parRole(@PathVariable String idRole) {
        return AgentFonea.consulterUtilisateursParRole(utilisateurs, idRole).stream()
                .map(UtilisateurController::vue)
                .toList();
    }

    private static ApiDtos.UtilisateurVue vue(Utilisateur utilisateur) {
        return new ApiDtos.UtilisateurVue(
                utilisateur.getIdUtilisateur(),
                utilisateur.getEmail(),
                utilisateur.getTelephone(),
                utilisateur.getIdRole(),
                utilisateur.isActif());
    }
}


