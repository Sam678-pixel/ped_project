package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import fonea.ped.entity.securite.Permission;
import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.RolePermission;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.infrastructure.securite.UtilisateurDetailsService;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.*;

class UtilisateurDetailsServiceTest {

    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final RoleRepository roles = mock(RoleRepository.class);
    private final RolePermissionRepository liens = mock(RolePermissionRepository.class);
    private final PermissionRepository permissions = mock(PermissionRepository.class);

    private final UtilisateurDetailsService service =
            new UtilisateurDetailsService(utilisateurs, roles, liens, permissions);

    private Utilisateur utilisateur() {
        return new Utilisateur("U1", "a@fonea.bi", "hash", null, "R1");
    }

    private void preparerRoleEtLiaison(boolean permissionActive) {
        when(roles.trouverParId("R1"))
                .thenReturn(Optional.of(new Role("R1", "ADMIN", "Administrateur")));
        when(liens.trouverParRole("R1"))
                .thenReturn(List.of(new RolePermission("R1", "P1")));
        when(permissions.trouverParId("P1")).thenReturn(Optional.of(
                new Permission("P1", "OFFRE_CREER", "CrÃ©er une offre", permissionActive)));
    }

    @Test
    @DisplayName("Module C - une permission active est accordee")
    void permissionActiveAccordee() {
        preparerRoleEtLiaison(true);

        assertThat(service.authorities(utilisateur()))
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_ADMIN", "PERM_OFFRE_CREER");
    }

    @Test
    @DisplayName("Module C - une permission desactivee n'est plus accordee")
    void permissionDesactiveeNonAccordee() {
        preparerRoleEtLiaison(false);

        assertThat(service.authorities(utilisateur()))
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_ADMIN")
                .doesNotContain("PERM_OFFRE_CREER");
    }

    @Test
    @DisplayName("Un role desactive ne donne aucune autorite")
    void roleDesactiveSansAutorite() {
        when(roles.trouverParId("R1"))
                .thenReturn(Optional.of(new Role("R1", "ADMIN", "Administrateur", false)));

        assertThat(service.authorities(utilisateur())).isEmpty();
    }
}





