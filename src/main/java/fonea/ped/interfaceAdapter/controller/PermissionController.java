package fonea.ped.interfaceAdapter.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Permission;
import fonea.ped.entity.securite.Role;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.parametres.RoleRepository;

/**
 * Module C - Catalogue des permissions (AdminSystÃ¨me).
 *
 * <p>Les cas d'usage sont portÃ©s par les mÃ©thodes de {@link AgentFonea} ; ce
 * contrÃ´leur ne fait que traduire HTTP â†” domaine.</p>
 */
@RestController
@RequestMapping("/api/permissions")
@PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
public class PermissionController {

    private final PermissionRepository permissions;
    private final RoleRepository roles;
    private final RolePermissionRepository liens;

    public PermissionController(PermissionRepository permissions,
                                RoleRepository roles,
                                RolePermissionRepository liens) {
        this.permissions = permissions;
        this.roles = roles;
        this.liens = liens;
    }

    /** Consulter le catalogue des permissions. */
    @GetMapping
    public List<ApiDtos.PermissionVue> lister() {
        return AgentFonea.consulterPermissions(permissions).stream()
                .map(PermissionController::vue)
                .toList();
    }

    /** Consulter les dÃ©tails d'une permission. */
    @GetMapping("/{idPermission}")
    public ApiDtos.PermissionVue consulter(@PathVariable String idPermission) {
        return vue(AgentFonea.consulterPermission(permissions, idPermission));
    }

    /** Ajouter une nouvelle permission. */
    @PostMapping
    public ApiDtos.PermissionVue creer(@RequestBody ApiDtos.CreerPermission corps) {
        return vue(AgentFonea.creerPermission(permissions,
                new Permission(null, corps.codePermission(), corps.description())));
    }

    /** Modifier les mÃ©tadonnÃ©es d'une permission ; les champs absents sont conservÃ©s. */
    @PutMapping("/{idPermission}")
    public ApiDtos.PermissionVue modifier(@PathVariable String idPermission,
                                          @RequestBody ApiDtos.ModifierPermission corps) {
        Permission existante = AgentFonea.consulterPermission(permissions, idPermission);
        String code = (corps.codePermission() == null || corps.codePermission().isBlank())
                ? existante.getCodePermission() : corps.codePermission();
        String description = corps.description() == null
                ? existante.getDescription() : corps.description();
        return vue(AgentFonea.modifierPermission(permissions,
                new Permission(idPermission, code, description, existante.isActif())));
    }

    /** Rendre une permission indisponible. */
    @PostMapping("/{idPermission}/desactiver")
    public ApiDtos.PermissionVue desactiver(@PathVariable String idPermission) {
        return vue(AgentFonea.desactiverPermission(permissions, idPermission));
    }

    /** Voir les rÃ´les possÃ©dant une permission. */
    @GetMapping("/{idPermission}/roles")
    public List<ApiDtos.RoleVue> roles(@PathVariable String idPermission) {
        return AgentFonea.consulterRolesParPermission(roles, liens, permissions, idPermission)
                .stream()
                .map(PermissionController::roleVue)
                .toList();
    }

    /** Ajouter une permission Ã  un rÃ´le. */
    @PostMapping("/{idPermission}/roles/{idRole}")
    public ApiDtos.RoleVue associer(@PathVariable String idPermission,
                                    @PathVariable String idRole) {
        AgentFonea.associerPermissionRole(liens, roles, permissions, idRole, idPermission);
        return roleVue(AgentFonea.consulterRole(roles, idRole));
    }

    /** Retirer une permission d'un rÃ´le. */
    @DeleteMapping("/{idPermission}/roles/{idRole}")
    public ResponseEntity<Void> retirer(@PathVariable String idPermission,
                                        @PathVariable String idRole) {
        AgentFonea.retirerPermissionRole(liens, roles, permissions, idRole, idPermission);
        return ResponseEntity.noContent().build();
    }

    private static ApiDtos.PermissionVue vue(Permission permission) {
        return new ApiDtos.PermissionVue(
                permission.getIdPermission(),
                permission.getCodePermission(),
                permission.getDescription(),
                permission.isActif());
    }

    private static ApiDtos.RoleVue roleVue(Role role) {
        return new ApiDtos.RoleVue(
                role.getIdRole(),
                role.getCodeRole(),
                role.getLibelleRole(),
                role.isActif());
    }
}




