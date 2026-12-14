package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import fonea.ped.entity.diplome.Diplome;
import fonea.ped.entity.entreprise.Entreprise;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.*;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.*;
import fonea.ped.infrastructure.securite.*;

/**
 * Tests du contexte de sécurité : rôles, permissions et portée des données
 * (RG-53 à RG-55).
 */
class UtilisateurCourantTest {

    private final EntrepriseRepository entrepriseRepository =
            mock(EntrepriseRepository.class);
    private final DiplomeRepository diplomeRepository = mock(DiplomeRepository.class);

    private final UtilisateurCourant utilisateurCourant =
            new UtilisateurCourant(entrepriseRepository, diplomeRepository);

    @AfterEach
    void nettoyerContexte() {
        SecurityContextHolder.clearContext();
    }

    private static void connecter(String... autorites) {
        List<SimpleGrantedAuthority> droits = java.util.Arrays.stream(autorites)
                .map(SimpleGrantedAuthority::new)
                .toList();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("USR-1", "jeton", droits));
    }

    @Test
    @DisplayName("L'administrateur est reconnu et voit toutes les ressources")
    void administrateurVoitTout() {
        connecter("ROLE_ADMIN", "PERM_CONNEXION");

        assertThat(utilisateurCourant.estAdmin()).isTrue();
        assertThat(utilisateurCourant.voitTout()).isTrue();
    }

    @Test
    @DisplayName("Un agent FONEA est identifie par son role metier, pas par AGENT_FONEA")
    void agentFoneaSansRoleTransitoire() {
        connecter("ROLE_RESPONSABLE_PRESELECTION");
        assertThat(utilisateurCourant.estAgentFonea()).isTrue();
        assertThat(utilisateurCourant.voitTout()).isTrue();

        connecter("ROLE_AGENT_FONEA");
        assertThat(utilisateurCourant.estAgentFonea()).isFalse();
        assertThat(utilisateurCourant.voitTout()).isFalse();
    }

    @Test
    @DisplayName("Une entreprise n'est pas consideree comme un agent FONEA")
    void entrepriseNaPasLaVisionGlobale() {
        connecter("ROLE_ENTREPRISE", "PERM_CONVENTION_CONSULTER");

        assertThat(utilisateurCourant.estAdmin()).isFalse();
        assertThat(utilisateurCourant.estAgentFonea()).isFalse();
        assertThat(utilisateurCourant.voitTout()).isFalse();
    }

    @Test
    @DisplayName("Une permission est exposee avec le prefixe PERM_")
    void permissionAvecPrefixe() {
        connecter("ROLE_DIPLOME", "PERM_CONTRAT_ACCEPTER");

        assertThat(utilisateurCourant.possede("CONTRAT_ACCEPTER")).isTrue();
        assertThat(utilisateurCourant.possede("CONTRAT_CREER")).isFalse();
    }

    @Test
    @DisplayName("Un agent FONEA peut agir sur n'importe quelle entreprise")
    void agentFoneaAgitSurToutesLesEntreprises() {
        connecter("ROLE_RESPONSABLE_PRESELECTION");

        utilisateurCourant.exigerEntreprise("ENT-1");
        utilisateurCourant.exigerDiplome("DIP-1");
    }

    @Test
    @DisplayName("Une entreprise est limitee a ses propres donnees")
    void entrepriseLimiteeASesDonnees() {
        connecter("ROLE_ENTREPRISE");
        when(entrepriseRepository.trouverToutes()).thenReturn(List.of(
                new Entreprise("ENT-1", "Entreprise 1", null, null, "USR-1")));

        utilisateurCourant.exigerEntreprise("ENT-1");

        assertThatThrownBy(() -> utilisateurCourant.exigerEntreprise("ENT-2"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("ENT-2");
    }

    @Test
    @DisplayName("Un diplome est limite a son propre profil")
    void diplomeLimiteASonProfil() {
        connecter("ROLE_DIPLOME");
        Diplome sien = new Diplome("DIP-1", "Nkurunziza", "Alice",
                LocalDate.of(1998, 5, 12), "F", "Licence", "2024",
                "Informatique", "USR-1");
        Diplome autre = new Diplome("DIP-2", "Autre", "Candidat",
                LocalDate.of(1999, 1, 1), "M", "Master", "2025",
                "Data", "USR-2");
        when(diplomeRepository.trouverParId("DIP-1")).thenReturn(Optional.of(sien));
        when(diplomeRepository.trouverParId("DIP-2")).thenReturn(Optional.of(autre));
        when(diplomeRepository.trouverTous()).thenReturn(List.of(sien, autre));

        utilisateurCourant.exigerDiplome("DIP-1");

        assertThatThrownBy(() -> utilisateurCourant.exigerDiplome("DIP-2"))
                .isInstanceOf(AccessDeniedException.class);
    }
}



