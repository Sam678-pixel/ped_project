package fonea.ped.test;

import fonea.ped.usecase.offres.ValiderLotPreselectionUseCase;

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
import fonea.ped.entity.exceptions.LotPreselectionDejaValideException;
import fonea.ped.entity.exceptions.LotPreselectionIncompletException;
import fonea.ped.entity.exceptions.LotPreselectionNonAffecteException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.LotPreselectionRepository;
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

class ValiderLotPreselectionUseCaseTest {

    private final LotPreselectionRepository lotPreselectionRepository = mock(LotPreselectionRepository.class);
    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);

    private ValiderLotPreselectionUseCase useCase;

    @BeforeEach
    void initialiser() {
        useCase = new ValiderLotPreselectionUseCase(
                lotPreselectionRepository,
                candidatureRepository,
                offreRepository,
                new ServiceClotureOffres(offreRepository));
    }

    private static OffresStages offre() {
        return new OffresStages("OFF-1", "Stage", "Description", "Bujumbura", 3,
                StatutOffre.CLOTUREE, 1, "POSTE", "DOMAINE", "CONV",
                LocalDate.of(2026, 1, 1), 1, "AG-1", null, null,
                null, null, null, null, false);
    }

    private static Candidature candidature(String id, StatutCandidature statut) {
        return new Candidature(id, LocalDate.now(), statut, "DIP-1", "PUB-1", List.of());
    }

    @Test
    @DisplayName("L'agent valide son lot quand toutes les candidatures sont traitees (RG-33)")
    void valideLotComplet() {
        LotPreselection lot = new LotPreselection("LOT-1", "OFF-1", "AG-1", 2,
                List.of("CAND-1", "CAND-2"));
        when(lotPreselectionRepository.trouverParId("LOT-1")).thenReturn(Optional.of(lot));
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre()));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature("CAND-1", StatutCandidature.PRESELECTIONNEE)));
        when(candidatureRepository.trouverParId("CAND-2"))
                .thenReturn(Optional.of(candidature("CAND-2", StatutCandidature.REJETEE)));
        when(lotPreselectionRepository.sauvegarder(any(LotPreselection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LotPreselection resultat = useCase.executer("LOT-1", "AG-1");

        assertThat(resultat.estValide()).isTrue();
        assertThat(resultat.getDateValidation()).isNotNull();
    }

    @Test
    @DisplayName("Un lot incomplet ne peut pas etre valide")
    void refuseLotIncomplet() {
        LotPreselection lot = new LotPreselection("LOT-1", "OFF-1", "AG-1", 2,
                List.of("CAND-1", "CAND-2"));
        when(lotPreselectionRepository.trouverParId("LOT-1")).thenReturn(Optional.of(lot));
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(offre()));
        when(candidatureRepository.trouverParId("CAND-1"))
                .thenReturn(Optional.of(candidature("CAND-1", StatutCandidature.PRESELECTIONNEE)));
        when(candidatureRepository.trouverParId("CAND-2"))
                .thenReturn(Optional.of(candidature("CAND-2", StatutCandidature.EN_ATTENTE)));

        assertThatThrownBy(() -> useCase.executer("LOT-1", "AG-1"))
                .isInstanceOf(LotPreselectionIncompletException.class);

        verify(lotPreselectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un agent ne peut pas valider le lot d'un autre")
    void refuseAutreAgent() {
        LotPreselection lot = new LotPreselection("LOT-1", "OFF-1", "AG-1", 1,
                List.of("CAND-1"));
        when(lotPreselectionRepository.trouverParId("LOT-1")).thenReturn(Optional.of(lot));

        assertThatThrownBy(() -> useCase.executer("LOT-1", "AG-2"))
                .isInstanceOf(LotPreselectionNonAffecteException.class);
    }

    @Test
    @DisplayName("Un lot deja valide ne peut pas etre revalide")
    void refuseDoubleValidation() {
        LotPreselection lot = new LotPreselection("LOT-1", "OFF-1", "AG-1", 1,
                List.of("CAND-1"));
        lot.valider(LocalDate.now());
        when(lotPreselectionRepository.trouverParId("LOT-1")).thenReturn(Optional.of(lot));

        assertThatThrownBy(() -> useCase.executer("LOT-1", "AG-1"))
                .isInstanceOf(LotPreselectionDejaValideException.class);
    }
}









