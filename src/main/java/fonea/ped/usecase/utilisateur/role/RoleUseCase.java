package fonea.ped.usecase.utilisateur.role;

import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import java.util.List;
import java.util.Optional;

/** Cas d'usage de consultation et d'affectation d'un rôle unique à un utilisateur. */
public class RoleUseCase {
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final RoleHistoryService roleHistoryService;
    private final RoleMapper roleMapper;

    public RoleUseCase(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository,
                       RoleHistoryService roleHistoryService, RoleMapper roleMapper) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.roleHistoryService = roleHistoryService;
        this.roleMapper = roleMapper;
    }

    public Optional<RoleResponse> consulterRoleUtilisateur(String idUtilisateur) {
        return utilisateurRepository.trouverParId(idUtilisateur).map(this::mapToRoleResponse);
    }

    public RoleResponse affecterRoleUtilisateur(String idUtilisateur, String codeRole) {
        Utilisateur utilisateur = utilisateurRepository.trouverParId(idUtilisateur)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + idUtilisateur));
        Role role = trouverOuCreerRole(codeRole);
        enregistrerChangement(utilisateur, role);
        utilisateur.changerRole(role.getIdRole());
        utilisateurRepository.sauvegarder(utilisateur);
        return mapToRoleResponse(utilisateur);
    }

    public RoleResponse changerRoleUtilisateur(String idUtilisateur, String codeRole) {
        return affecterRoleUtilisateur(idUtilisateur, codeRole);
    }

    public boolean retirerRoleUtilisateur(String idUtilisateur) {
        Utilisateur utilisateur = utilisateurRepository.trouverParId(idUtilisateur)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + idUtilisateur));
        Role role = roleRepository.trouverParId(utilisateur.getIdRole())
                .orElseThrow(() -> new IllegalArgumentException("Rôle introuvable : " + utilisateur.getIdRole()));
        roleHistoryService.enregistrerRetrait(utilisateur, role.getCodeRole());
        return true;
    }

    public List<RoleHistoryDto> consulterHistoriqueAffectations(String idUtilisateur) {
        return roleHistoryService.getHistoriqueByUtilisateur(idUtilisateur);
    }

    private void enregistrerChangement(Utilisateur utilisateur, Role nouveauRole) {
        if (utilisateur.getIdRole() != null) {
            roleRepository.trouverParId(utilisateur.getIdRole()).ifPresent(ancien ->
                    roleHistoryService.enregistrerAffectation(utilisateur, ancien.getCodeRole(), nouveauRole.getCodeRole()));
        }
    }

    private Role trouverOuCreerRole(String codeRole) {
        return roleRepository.trouverTous().stream()
                .filter(role -> role.getCodeRole().equals(codeRole))
                .findFirst()
                .orElseGet(() -> roleRepository.sauvegarder(
                        new Role(roleRepository.prochainId(), codeRole, codeRole)));
    }

    private RoleResponse mapToRoleResponse(Utilisateur utilisateur) {
        Role role = roleRepository.trouverParId(utilisateur.getIdRole()).orElse(null);
        return new RoleResponse(utilisateur.getIdUtilisateur(), utilisateur.getEmail(),
                roleMapper.toDto(role), role == null ? List.of() : List.of(roleMapper.toDto(role)));
    }
}
