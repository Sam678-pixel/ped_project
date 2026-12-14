package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.*;
import fonea.ped.entity.securite.*;

class AgentFoneaTest {

    @Test
    @DisplayName("Le nom de l'agent est obligatoire")
    void nomObligatoire() {
        assertThatThrownBy(() -> new AgentFonea("A1", null, "Jean", "ChargÃ©", "U1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nom");
        assertThatThrownBy(() -> new AgentFonea("A1", "   ", "Jean", "ChargÃ©", "U1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Getters de l'agent")
    void getters() {
        AgentFonea a = new AgentFonea("A1", "Mugisha", "Jean", "ChargÃ© de suivi", "U1");
        assertThat(a.getIdAgent()).isEqualTo("A1");
        assertThat(a.getNom()).isEqualTo("Mugisha");
        assertThat(a.getPrenom()).isEqualTo("Jean");
        assertThat(a.getFonction()).isEqualTo("ChargÃ© de suivi");
        assertThat(a.getIdUtilisateur()).isEqualTo("U1");
    }

    @Test
    @DisplayName("CoordonnÃ©es complÃ¨tes de l'agent")
    void coordonnees() {
        AgentFonea a = new AgentFonea("A1", "Mugisha", "Jean", "ChargÃ© de suivi", "U1",
                "jean.mugisha@fonea.bi", "M", "+257 79 00 00 01",
                "Avenue de l'IndÃ©pendance, Bujumbura");
        assertThat(a.getEmail()).isEqualTo("jean.mugisha@fonea.bi");
        assertThat(a.getSexe()).isEqualTo("M");
        assertThat(a.getTelephone()).isEqualTo("+257 79 00 00 01");
        assertThat(a.getAdresse()).isEqualTo("Avenue de l'IndÃ©pendance, Bujumbura");
    }

    @Test
    @DisplayName("Egalite basee sur l'identifiant")
    void egaliteParId() {
        assertThat(new AgentFonea("A1", "Mugisha", "Jean", "X", "U1"))
                .isEqualTo(new AgentFonea("A1", "Autre", "Autre", "Y", "U2"));
        assertThat(new AgentFonea("A1", "Mugisha", "Jean", "X", "U1"))
                .isNotEqualTo(new AgentFonea("A2", "Mugisha", "Jean", "X", "U1"));
    }

    @Test
    @DisplayName("Module A - consulter les utilisateurs et filtrer par role")
    void consulterUtilisateurs() {
        UtilisateurRepository depot = depotUtilisateurs(
                new Utilisateur("U1", "a@fonea.bi", "p", null, "R1"),
                new Utilisateur("U2", "b@fonea.bi", "p", null, "R2"));

        assertThat(AgentFonea.consulterUtilisateurs(depot)).hasSize(2);
        assertThat(AgentFonea.consulterUtilisateur(depot, "U1").getEmail())
                .isEqualTo("a@fonea.bi");
        assertThat(AgentFonea.consulterUtilisateursParRole(depot, "R2"))
                .extracting(Utilisateur::getIdUtilisateur)
                .containsExactly("U2");
    }

    @Test
    @DisplayName("Module A - creer, modifier et reinitialiser un utilisateur")
    void cycleDeVieUtilisateur() {
        UtilisateurRepository depot = depotUtilisateurs();

        Utilisateur cree = AgentFonea.creerUtilisateur(depot,
                new Utilisateur(null, "new@fonea.bi", "hash", null, "R1"));
        assertThat(cree.getIdUtilisateur()).isEqualTo("USR-GEN");

        Utilisateur modifie = AgentFonea.modifierUtilisateur(depot,
                new Utilisateur("USR-GEN", "new2@fonea.bi", "hash2", "0788", "R2"));
        assertThat(modifie.getEmail()).isEqualTo("new2@fonea.bi");
        assertThat(modifie.getPassword()).isEqualTo("hash2");

        Utilisateur reinitialise = AgentFonea.reinitialiserMotDePasse(
                depot, "USR-GEN", "nouveauHash");
        assertThat(reinitialise.getPassword()).isEqualTo("nouveauHash");
    }

    @Test
    @DisplayName("Module A - activer, desactiver et consulter le statut")
    void statutDuCompte() {
        UtilisateurRepository depot = depotUtilisateurs(
                new Utilisateur("U1", "a@fonea.bi", "p", null, "R1"));

        assertThat(AgentFonea.consulterStatutCompte(depot, "U1"))
                .isEqualTo(AgentFonea.STATUT_ACTIF);
        AgentFonea.desactiverUtilisateur(depot, "U1");
        assertThat(AgentFonea.consulterStatutCompte(depot, "U1"))
                .isEqualTo(AgentFonea.STATUT_INACTIF);
        AgentFonea.activerUtilisateur(depot, "U1");
        assertThat(AgentFonea.consulterStatutCompte(depot, "U1"))
                .isEqualTo(AgentFonea.STATUT_ACTIF);
    }

    @Test
    @DisplayName("Module B - creer, modifier, activer et desactiver un role")
    void cycleDeVieRole() {
        RoleRepository depot = depotRoles();

        Role cree = AgentFonea.creerRole(depot, new Role(null, "TEST", "Test"));
        assertThat(cree.getIdRole()).isEqualTo("ROL-GEN");

        Role modifie = AgentFonea.modifierRole(depot,
                new Role("ROL-GEN", "TEST2", "Test 2"));
        assertThat(modifie.getLibelleRole()).isEqualTo("Test 2");

        AgentFonea.desactiverRole(depot, "ROL-GEN");
        assertThat(AgentFonea.consulterRole(depot, "ROL-GEN").isActif()).isFalse();
        AgentFonea.activerRole(depot, "ROL-GEN");
        assertThat(AgentFonea.consulterRole(depot, "ROL-GEN").isActif()).isTrue();
        assertThat(AgentFonea.consulterRoles(depot)).hasSize(1);
    }

    @Test
    @DisplayName("Utilisateur ou role introuvable")
    void referencesIntrouvables() {
        assertThatThrownBy(() -> AgentFonea.consulterUtilisateur(depotUtilisateurs(), "X"))
                .isInstanceOf(ReferenceIntrouvableException.class);
        assertThatThrownBy(() -> AgentFonea.consulterRole(depotRoles(), "X"))
                .isInstanceOf(ReferenceIntrouvableException.class);
    }

    private UtilisateurRepository depotUtilisateurs(Utilisateur... initiaux) {
        List<Utilisateur> stock = new ArrayList<>(List.of(initiaux));
        return new UtilisateurRepository() {
            @Override public Utilisateur sauvegarder(Utilisateur u) {
                stock.removeIf(x -> x.getIdUtilisateur().equals(u.getIdUtilisateur()));
                stock.add(u);
                return u;
            }
            @Override public Optional<Utilisateur> trouverParId(String id) {
                return stock.stream().filter(x -> x.getIdUtilisateur().equals(id)).findFirst();
            }
            @Override public Optional<Utilisateur> trouverParEmail(String email) {
                return stock.stream().filter(x -> x.getEmail().equals(email)).findFirst();
            }
            @Override public List<Utilisateur> trouverTous() {
                return new ArrayList<>(stock);
            }
            @Override public boolean existeParId(String id) {
                return trouverParId(id).isPresent();
            }
            @Override public String prochainId() {
                return "USR-GEN";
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
}




