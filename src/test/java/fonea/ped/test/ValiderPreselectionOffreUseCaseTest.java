package fonea.ped.test;

import fonea.ped.usecase.offres.ValiderPreselectionOffreUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.LotsPreselectionNonValidesException;
import fonea.ped.entity.exceptions.RepartitionPreselectionInvalideException;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.LotPreselectionRepository;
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

class ValiderPreselectionOffreUseCaseTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final LotPreselectionRepository lotPreselectionRepository = mock(LotPreselectionRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);

    private ValiderPreselectionOffreUseCase useCase;

    @BeforeEach
    void initialiser() {
        useCase = new ValiderPreselectionOffreUseCase(
                offreRepository,
                new ServiceClotureOffres(offreRepository),
                lotPreselectionRepository,
                preselectionRepository);
    }

    private static OffresStages offre() {
        return new OffresStages("OFF-1", "Stage", "Description", "Bujumbura", 3,
                StatutOffre.CLOTUREE, 1, "POSTE", "DOMAINE", "CONV",
                LocalDate.of(2026, 1, 1), 1, "AG-1", null, null,
                null, null, null, null, false);
    }

    private static LotPreselection lotValide(String id, String agent) {
        LotPreselection lot = new LotPreselection(id, "OFF-1", agent, 1,
                List.of("CAND-" + id));
        lot.valider(LocalDate.of(2026, 1, 1));
        return lot;
    }

    @Test
    @DisplayName("Tous les lots valides valident la preselection de l'offre (RG-34, RG-37)")
    void valideLaPreselectionDeLOffre() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre()));
        when(lotPreselectionRepository.trouverParOffre("OFF-1")).thenReturn(List.of(
                lotValide("LOT-1", "AG-1"), lotValide("LOT-2", "AG-2")));
        Preselection preselection = new Preselection("PRE-1", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "AG-1", "CAND-1");
        when(preselectionRepository.trouverParOffre("OFF-1"))
                .thenReturn(List.of(preselection));
        when(preselectionRepository.sauvegarder(any(Preselection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<Preselection> resultat = useCase.executer("OFF-1");

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).estValidee()).isTrue();
        assertThat(resultat.get(0).getDateFinValidite())
                .isEqualTo(LocalDate.now().plusMonths(3));
        verify(preselectionRepository).sauvegarder(preselection);
    }

    @Test
    @DisplayName("Un lot non valide bloque la validation de l'offre")
    void refuseLotsNonValides() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre()));
        when(lotPreselectionRepository.trouverParOffre("OFF-1")).thenReturn(List.of(
                lotValide("LOT-1", "AG-1"),
                new LotPreselection("LOT-2", "OFF-1", "AG-2", 1, List.of("CAND-2"))));

        assertThatThrownBy(() -> useCase.executer("OFF-1"))
                .isInstanceOf(LotsPreselectionNonValidesException.class);

        verify(preselectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Sans lot, la preselection de l'offre ne peut pas etre validee")
    void refuseSansLot() {
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre()));
        when(lotPreselectionRepository.trouverParOffre("OFF-1")).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.executer("OFF-1"))
                .isInstanceOf(RepartitionPreselectionInvalideException.class);
    }
}









