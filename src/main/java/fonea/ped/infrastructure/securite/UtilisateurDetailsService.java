package fonea.ped.infrastructure.securite;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import fonea.ped.entity.securite.Permission;
import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.RolePermission;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * Charge un utilisateur et ses autorisations depuis la base.
 *
 * <p>Le modÃ¨le {@code Role â†’ Permission} existait dÃ©jÃ  en base mais n'Ã©tait
 * reliÃ© Ã  rien : chaque permission est exposÃ©e comme autoritÃ© Spring
 * {@code PERM_<CODE>} et chaque rÃ´le comme {@code ROLE_<CODE>}.</p>
 */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository,
                                     RoleRepository roleRepository,
                                     RolePermissionRepository rolePermissionRepository,
                                     PermissionRepository permissionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifiant) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.trouverParId(identifiant)
                .or(() -> utilisateurRepository.trouverParEmail(identifiant))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur inconnu : " + identifiant));

        return User.withUsername(utilisateur.getIdUtilisateur())
                .password(utilisateur.getPassword())
                .disabled(!utilisateur.isActif())
                .authorities(authorities(utilisateur))
                .build();
    }

    public List<GrantedAuthority> authorities(Utilisateur utilisateur) {
        List<GrantedAuthority> autorites = new ArrayList<>();
        if (utilisateur.getIdRole() == null) {
            return autorites;
        }
        Role role = roleRepository.trouverParId(utilisateur.getIdRole()).orElse(null);
        if (role == null || !role.isActif()) {
            return autorites;
        }
        autorites.add(new SimpleGrantedAuthority("ROLE_" + role.getCodeRole()));
        for (RolePermission liaison : rolePermissionRepository.trouverParRole(role.getIdRole())) {
            Permission permission = permissionRepository
                    .trouverParId(liaison.getIdPermission())
                    .orElse(null);
            if (permission != null && permission.isActif()) {
                autorites.add(new SimpleGrantedAuthority("PERM_" + permission.getCodePermission()));
            }
        }
        return autorites;
    }

    public String codeRole(Utilisateur utilisateur) {
        if (utilisateur.getIdRole() == null) {
            return null;
        }
        return roleRepository.trouverParId(utilisateur.getIdRole())
                .map(Role::getCodeRole)
                .orElse(null);
    }
}




