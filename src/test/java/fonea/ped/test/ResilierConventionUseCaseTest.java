package fonea.ped.test;

import fonea.ped.usecase.convention.ResilierConventionUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.MotifResiliation;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.convention.MotifResiliationRepository;
import fonea.ped.usecase.ResiliationMotifRepository;
import fonea.ped.usecase.ResiliationRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.contrat.ContratRepository;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.diplome.DiplomeRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.insertion.InsertionRepository;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationRepository;
import fonea.ped.usecase.notification.NotificationsUtilisateur;
import fonea.ped.usecase.notification.NotificationsRecrutement;
import fonea.ped.usecase.notification.DiffusionNotifications;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.utilisateur.AgentFoneaRepository;
import fonea.ped.usecase.parametres.CompetenceRepository;
import fonea.ped.usecase.parametres.SecteurRepository;
import fonea.ped.usecase.parametres.CritereRepository;
import fonea.ped.usecase.parametres.DomaineRepository;
import fonea.ped.usecase.*;

class ResilierConventionUseCaseTest {

    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final ResiliationRepository resiliationRepository = mock(ResiliationRepository.class);
    private final MotifResiliationRepository motifResiliationRepository =
            mock(MotifResiliationRepository.class);
    private final ResiliationMotifRepository resiliationMotifRepository =
            mock(ResiliationMotifRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);

    private final ResilierConventionUseCase useCase = new ResilierConventionUseCase(
            conventionRepository,
            resiliationRepository,
            motifResiliationRepository,
            resiliationMotifRepository,
            offreRepository,
            publicationRepository,
            candidatureRepository,
            preselectionRepository);

    private static Convention convention() {
        return new Convention(
                "CNV-1", LocalDate.now(), 10.0, 5.0,
                StatutConvention.ACTIVE, new TypeConvention("TYP_STAGE"), "ENT-1",
                "storage/conventions/CNV-1.pdf", "hash-1");
    }

    private static OffresStages offre(String id, StatutOffre statut) {
        return new OffresStages(id, "Offre " + id, "Description", "Bujumbura",
                6, statut, 2, "POS-1", "DOM-1", "CNV-1");
    }

    private static Publication publication(String id, String idOffre) {
        return new Publication(id, LocalDate.now(), LocalDate.now().plusDays(30), "AG-1", idOffre);
    }

    private static Candidature candidature(String id, String idPublication, StatutCandidature statut) {
        return new Candidature(id, LocalDate.now(), statut, "DIP-1", idPublication, List.of());
    }

    private static Preselection preselection(String id, String idCandidature) {
        return new Preselection(id, LocalDate.now(), StatutCandidature.PRESELECTIONNEE,
                "AG-1", idCandidature);
    }

    @Test
    @DisplayName("RG-06 : offres publiees/suspendues retirees, cloturees conservees, candidatures en amont annulees")
    void appliqueRg06() {
        Convention convention = convention();
        MotifResiliation motif = new MotifResiliation("MR-1", "Fin de partenariat");

        OffresStages publiee = offre("OFF-PUB", StatutOffre.PUBLIEE);
        OffresStages suspendue = offre("OFF-SUS", StatutOffre.SUSPENDUE);
        OffresStages cloturee = offre("OFF-CLO", StatutOffre.CLOTUREE);

        Candidature enAttente = candidature("C1", "PUB-PUB", StatutCandidature.EN_ATTENTE);
        Candidature selectionnee = candidature("C2", "PUB-PUB", StatutCandidature.SELECTIONNEE);
        Candidature preselectionnee = candidature("C3", "PUB-SUS", StatutCandidature.PRESELECTIONNEE);
        Candidature clotureePreselectionnee =
                candidature("C4", "PUB-CLO", StatutCandidature.PRESELECTIONNEE);
        Candidature clotureeValidee = candidature("C5", "PUB-CLO", StatutCandidature.VALIDEE);
        Candidature clotureeEnAttente = candidature("C6", "PUB-CLO", StatutCandidature.EN_ATTENTE);

        Preselection p1 = preselection("P1", "C1");
        Preselection p3 = preselection("P3", "C3");
        Preselection p4 = preselection("P4", "C4");
        Preselection p6 = preselection("P6", "C6");

        when(conventionRepository.trouverParId("CNV-1")).thenReturn(Optional.of(convention));
        when(motifResiliationRepository.trouverParId("MR-1")).thenReturn(Optional.of(motif));
        when(resiliationRepository.prochainId()).thenReturn("RSL-1");

        when(offreRepository.trouverParConvention("CNV-1"))
                .thenReturn(List.of(publiee, suspendue, cloturee));
        when(publicationRepository.trouverParOffre("OFF-PUB"))
                .thenReturn(List.of(publication("PUB-PUB", "OFF-PUB")));
        when(publicationRepository.trouverParOffre("OFF-SUS"))
                .thenReturn(List.of(publication("PUB-SUS", "OFF-SUS")));
        when(publicationRepository.trouverParOffre("OFF-CLO"))
                .thenReturn(List.of(publication("PUB-CLO", "OFF-CLO")));

        when(candidatureRepository.trouverParPublication("PUB-PUB"))
                .thenReturn(List.of(enAttente, selectionnee));
        when(candidatureRepository.trouverParPublication("PUB-SUS"))
                .thenReturn(List.of(preselectionnee));
        when(candidatureRepository.trouverParPublication("PUB-CLO"))
                .thenReturn(List.of(clotureePreselectionnee, clotureeValidee, clotureeEnAttente));

        when(preselectionRepository.trouverParCandidature("C1")).thenReturn(List.of(p1));
        when(preselectionRepository.trouverParCandidature("C3")).thenReturn(List.of(p3));
        when(preselectionRepository.trouverParCandidature("C4")).thenReturn(List.of(p4));
        when(preselectionRepository.trouverParCandidature("C6")).thenReturn(List.of(p6));

        ResilierConventionResponse response = useCase.executer(
                new ResilierConventionRequest("CNV-1", "MR-1", "Depart anticipe", "USR-DG"));

        assertThat(convention.getStatutConvention()).isEqualTo(StatutConvention.RESILIEE);
        assertThat(publiee.getStatutOffre()).isEqualTo(StatutOffre.RETIREE);
        assertThat(suspendue.getStatutOffre()).isEqualTo(StatutOffre.RETIREE);
        assertThat(cloturee.getStatutOffre()).isEqualTo(StatutOffre.CLOTUREE);

        assertThat(enAttente.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(preselectionnee.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(clotureePreselectionnee.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(clotureeEnAttente.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(selectionnee.getStatutCandidature()).isEqualTo(StatutCandidature.SELECTIONNEE);
        assertThat(clotureeValidee.getStatutCandidature()).isEqualTo(StatutCandidature.VALIDEE);

        assertThat(p1.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(p3.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(p4.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(p6.getStatutPreselection()).isEqualTo(StatutCandidature.CADUQUE);

        assertThat(response.getOffresAnnulees()).containsExactly("OFF-PUB", "OFF-SUS");
        assertThat(response.getCandidaturesAnnulees()).isEqualTo(4);
        assertThat(response.getMotif()).isEqualTo(motif);
        assertThat(response.getPrecision()).isEqualTo("Depart anticipe");
        assertThat(response.getInitiateur()).isEqualTo("USR-DG");

        verify(offreRepository, times(2)).mettreAJour(any(OffresStages.class), anyInt());
        verify(offreRepository, never()).supprimer(anyString());
        verify(candidatureRepository, times(4)).sauvegarder(any(Candidature.class));
        verify(preselectionRepository, times(4)).sauvegarder(any(Preselection.class));
        verify(resiliationMotifRepository).sauvegarder(argThat(liaison ->
                "RSL-1".equals(liaison.getIdResiliation())
                        && "MR-1".equals(liaison.getIdMotifResiliation())));
        verify(conventionRepository).sauvegarder(convention);
    }

    @Test
    @DisplayName("Un motif inconnu du referentiel est refuse")
    void refuseUnMotifInconnu() {
        when(conventionRepository.trouverParId("CNV-1"))
                .thenReturn(Optional.of(convention()));
        when(motifResiliationRepository.trouverParId("MR-X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.executer(
                new ResilierConventionRequest("CNV-1", "MR-X", null, "USR-DG")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("n'existe pas");

        verify(resiliationRepository, never()).sauvegarder(any());
        verify(conventionRepository, never()).sauvegarder(any());
    }
}









