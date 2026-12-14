package fonea.ped.interfaceAdapter.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.interfaceAdapter.controller.ApiDtos;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * Module B â€” Gestion des rÃ´les / profils (AdminSystÃ¨me).
 *
 * <p>Les cas d'usage sont portÃ©s par les mÃ©thodes de {@link AgentFonea} ; ce
 * contrÃ´leur ne fait que traduire HTTP â†” domaine.</p>
 */
@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
public class RoleController {

    private final RoleRepository roles;
    private final UtilisateurRepository utilisateurs;

    public RoleController(RoleRepository roles, UtilisateurRepository utilisateurs) {
        this.roles = roles;
        this.utilisateurs = utilisateurs;
    }

    /** Afficher tous les rÃ´les. */
    @GetMapping
    public List<ApiDtos.RoleVue> lister() {
        return AgentFonea.consulterRoles(roles).stream()
                .map(RoleController::vue)
                .toList();
    }

    /** Consulter les dÃ©tails d'un rÃ´le. */
    @GetMapping("/{idRole}")
    public ApiDtos.RoleVue consulter(@PathVariable String idRole) {
        return vue(AgentFonea.consulterRole(roles, idRole));
    }

    /** CrÃ©er un nouveau rÃ´le. */
    @PostMapping
    public ApiDtos.RoleVue creer(@RequestBody ApiDtos.CreerRole corps) {
        return vue(AgentFonea.creerRole(roles,
                new Role(null, corps.codeRole(), corps.libelleRole())));
    }

    /** Modifier le nom ou la description d'un rÃ´le ; les champs absents sont conservÃ©s. */
    @PutMapping("/{idRole}")
    public ApiDtos.RoleVue modifier(@PathVariable String idRole,
                                    @RequestBody ApiDtos.ModifierRole corps) {
        Role existant = AgentFonea.consulterRole(roles, idRole);
        String codeRole = (corps.codeRole() == null || corps.codeRole().isBlank())
                ? existant.getCodeRole() : corps.codeRole();
        String libelleRole = (corps.libelleRole() == null || corps.libelleRole().isBlank())
                ? existant.getLibelleRole() : corps.libelleRole();
        return vue(AgentFonea.modifierRole(roles,
                new Role(idRole, codeRole, libelleRole, existant.isActif())));
    }

    /** RÃ©activer un rÃ´le. */
    @PostMapping("/{idRole}/activer")
    public ApiDtos.RoleVue activer(@PathVariable String idRole) {
        return vue(AgentFonea.activerRole(roles, idRole));
    }

    /** DÃ©sactiver un rÃ´le. */
    @PostMapping("/{idRole}/desactiver")
    public ApiDtos.RoleVue desactiver(@PathVariable String idRole) {
        return vue(AgentFonea.desactiverRole(roles, idRole));
    }

    /** Afficher les utilisateurs associÃ©s Ã  un rÃ´le. */
    @GetMapping("/{idRole}/utilisateurs")
    public List<ApiDtos.UtilisateurVue> utilisateurs(@PathVariable String idRole) {
        return AgentFonea.consulterUtilisateursParRole(utilisateurs, idRole).stream()
                .map(RoleController::utilisateurVue)
                .toList();
    }

    private static ApiDtos.RoleVue vue(Role role) {
        return new ApiDtos.RoleVue(
                role.getIdRole(),
                role.getCodeRole(),
                role.getLibelleRole(),
                role.isActif());
    }

    private static ApiDtos.UtilisateurVue utilisateurVue(Utilisateur utilisateur) {
        return new ApiDtos.UtilisateurVue(
                utilisateur.getIdUtilisateur(),
                utilisateur.getEmail(),
                utilisateur.getTelephone(),
                utilisateur.getIdRole(),
                utilisateur.isActif());
    }
}



