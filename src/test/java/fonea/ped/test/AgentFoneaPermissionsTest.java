package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.entity.securite.AgentFonea;
import fonea.ped.entity.securite.Permission;
import fonea.ped.entity.securite.Role;
import fonea.ped.entity.securite.RolePermission;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.*;

class AgentFoneaPermissionsTest {

    @Test
    @DisplayName("Module C - consulter le catalogue et les details d'une permission")
    void consulterCatalogueEtDetails() {
        PermissionRepository depot = depotPermissions(
                new Permission("P1", "OFFRE_CREER", "Creer une offre"),
                new Permission("P2", "OFFRE_LIRE", "Lire les offres"));

        assertThat(AgentFonea.consulterPermissions(depot))
                .extracting(Permission::getIdPermission)
                .containsExactlyInAnyOrder("P1", "P2");
        assertThat(AgentFonea.consulterPermission(depot, "P1").getCodePermission())
                .isEqualTo("OFFRE_CREER");
        assertThatThrownBy(() -> AgentFonea.consulterPermission(depot, "P9"))
                .isInstanceOf(ReferenceIntrouvableException.class);
    }

    @Test
    @DisplayName("Module C - creer une permission avec identifiant genere et code unique")
    void creerPermission() {
        PermissionRepository depot = depotPermissions();

        Permission creee = AgentFonea.creerPermission(depot,
                new Permission(null, "OFFRE_LIRE", "Lire les offres"));
        assertThat(creee.getIdPermission()).isEqualTo("PRM-GEN");
        assertThat(creee.isActif()).isTrue();

        Permission explicite = AgentFonea.creerPermission(depot,
                new Permission("P9", "OFFRE_MODIFIER", "Modifier une offre"));
        assertThat(explicite.getIdPermission()).isEqualTo("P9");

        assertThatThrownBy(() -> AgentFonea.creerPermission(depot,
                new Permission(null, "offre_lire", "Doublon")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("existe dÃ©jÃ ");
    }

    @Test
    @DisplayName("Module C - modifier les metadonnees sans reactiver la permission")
    void modifierPermission() {
        PermissionRepository depot = depotPermissions(
                new Permission("P1", "ANCIEN", "Ancienne", false),
                new Permission("P2", "AUTRE", "Autre"));

        Permission modifiee = AgentFonea.modifierPermission(depot,
                new Permission("P1", "NOUVEAU", "Nouvelle description", true));
        assertThat(modifiee.getCodePermission()).isEqualTo("NOUVEAU");
        assertThat(modifiee.getDescription()).isEqualTo("Nouvelle description");
        assertThat(modifiee.isActif()).isFalse();

        assertThatThrownBy(() -> AgentFonea.modifierPermission(depot,
                new Permission("P1", "AUTRE", "Doublon")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("existe dÃ©jÃ ");

        Permission memeCode = AgentFonea.modifierPermission(depot,
                new Permission("P1", "NOUVEAU", "Description 2"));
        assertThat(memeCode.getDescription()).isEqualTo("Description 2");
    }

    @Test
    @DisplayName("Module C - desactiver une permission")
    void desactiverPermission() {
        PermissionRepository depot = depotPermissions(
                new Permission("P1", "OFFRE_LIRE", "Lire les offres"));

        Permission desactivee = AgentFonea.desactiverPermission(depot, "P1");
        assertThat(desactivee.isActif()).isFalse();
        assertThat(AgentFonea.consulterPermission(depot, "P1").isActif()).isFalse();

        assertThatThrownBy(() -> AgentFonea.desactiverPermission(depot, "P9"))
                .isInstanceOf(ReferenceIntrouvableException.class);
    }

    @Test
    @DisplayName("Module C - associer et retirer une permission a un role")
    void associerEtRetirerPermissionRole() {
        RoleRepository roles = depotRoles(
                new Role("R1", "AGENT", "Agent"),
                new Role("R2", "ADMIN", "Administrateur"));
        PermissionRepository permissions = depotPermissions(
                new Permission("P1", "OFFRE_LIRE", "Lire les offres"));
        RolePermissionRepository liens = depotLiens();

        AgentFonea.associerPermissionRole(liens, roles, permissions, "R2", "P1");
        assertThat(liens.existe("R2", "P1")).isTrue();

        AgentFonea.associerPermissionRole(liens, roles, permissions, "R2", "P1");
        assertThat(liens.trouverParRole("R2")).hasSize(1);

        assertThatThrownBy(() -> AgentFonea.associerPermissionRole(
                liens, roles, permissions, "R9", "P1"))
                .isInstanceOf(ReferenceIntrouvableException.class);
        assertThatThrownBy(() -> AgentFonea.associerPermissionRole(
                liens, roles, permissions, "R2", "P9"))
                .isInstanceOf(ReferenceIntrouvableException.class);

        AgentFonea.retirerPermissionRole(liens, roles, permissions, "R2", "P1");
        assertThat(liens.existe("R2", "P1")).isFalse();
        assertThatThrownBy(() -> AgentFonea.retirerPermissionRole(
                liens, roles, permissions, "R2", "P1"))
                .isInstanceOf(ReferenceIntrouvableException.class);
    }

    @Test
    @DisplayName("Module C - lister les roles par permission, tries par code")
    void consulterRolesParPermission() {
        RoleRepository roles = depotRoles(
                new Role("R1", "ZETA", "Zeta"),
                new Role("R2", "ALPHA", "Alpha"));
        PermissionRepository permissions = depotPermissions(
                new Permission("P1", "OFFRE_LIRE", "Lire les offres"));
        RolePermissionRepository liens = depotLiens(
                new RolePermission("R1", "P1"),
                new RolePermission("R2", "P1"),
                new RolePermission("R1", "P9"));

        assertThat(AgentFonea.consulterRolesParPermission(roles, liens, permissions, "P1"))
                .extracting(Role::getCodeRole)
                .containsExactly("ALPHA", "ZETA");

        assertThatThrownBy(() -> AgentFonea.consulterRolesParPermission(
                roles, liens, permissions, "P9"))
                .isInstanceOf(ReferenceIntrouvableException.class);
    }

    private PermissionRepository depotPermissions(Permission... initiaux) {
        List<Permission> stock = new ArrayList<>(List.of(initiaux));
        return new PermissionRepository() {
            @Override public Permission sauvegarder(Permission p) {
                stock.removeIf(x -> x.getIdPermission().equals(p.getIdPermission()));
                stock.add(p);
                return p;
            }
            @Override public Optional<Permission> trouverParId(String id) {
                return stock.stream().filter(x -> x.getIdPermission().equals(id)).findFirst();
            }
            @Override public List<Permission> trouverTous() {
                return new ArrayList<>(stock);
            }
            @Override public String prochainId() {
                return "PRM-GEN";
            }
        };
    }

    private RoleRepository depotRoles(Role... initiaux) {
        List<Role> stock = new ArrayList<>(List.of(initiaux));
        return new RoleRepository() {
            @Override public Role sauvegarder(Role r) {
                stock.removeIf(x -> x.getIdRole().equals(r.getIdRole()));
                stock.add(r);
                return r;
            }
            @Override public Optional<Role> trouverParId(String id) {
                return stock.stream().filter(x -> x.getIdRole().equals(id)).findFirst();
            }
            @Override public List<Role> trouverTous() {
                return new ArrayList<>(stock);
            }
            @Override public boolean existeParId(String id) {
                return trouverParId(id).isPresent();
            }
            @Override public String prochainId() {
                return "ROL-GEN";
            }
        };
    }

    private RolePermissionRepository depotLiens(RolePermission... initiaux) {
        List<RolePermission> stock = new ArrayList<>(List.of(initiaux));
        return new RolePermissionRepository() {
            @Override public RolePermission sauvegarder(RolePermission lien) {
                if (!existe(lien.getIdRole(), lien.getIdPermission())) {
                    stock.add(lien);
                }
                return lien;
            }
            @Override public List<RolePermission> trouverParRole(String idRole) {
                return stock.stream().filter(x -> x.getIdRole().equals(idRole)).toList();
            }
            @Override public List<RolePermission> trouverParPermission(String idPermission) {
                return stock.stream()
                        .filter(x -> x.getIdPermission().equals(idPermission))
                        .toList();
            }
            @Override public boolean existe(String idRole, String idPermission) {
                return stock.stream().anyMatch(x -> x.getIdRole().equals(idRole)
                        && x.getIdPermission().equals(idPermission));
            }
            @Override public void supprimer(String idRole, String idPermission) {
                stock.removeIf(x -> x.getIdRole().equals(idRole)
                        && x.getIdPermission().equals(idPermission));
            }
        };
    }
}





