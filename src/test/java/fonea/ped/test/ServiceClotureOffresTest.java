package fonea.ped.test;

import fonea.ped.usecase.offres.ServiceClotureOffres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.usecase.offres.OffreRepository;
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

/** Tests de la clôture paresseuse à la lecture et à la postulation (RG-18). */
class ServiceClotureOffresTest {

    private final OffreRepository offreRepository = mock(OffreRepository.class);
    private final ServiceClotureOffres service = new ServiceClotureOffres(offreRepository);

    private static OffresStages offre(LocalDate cloture) {
        return new OffresStages(
                "OFF-1", "Stage", "Description", "Bujumbura", 6, StatutOffre.PUBLIEE, 2,
                "POS-1", "DOM-1", "CNV-1", cloture, 1,
                "AG-1", "AG-1", null,
                LocalDateTime.now().minusDays(10), null, null, null, true);
    }

    @Test
    @DisplayName("Une offre échue est clôturée immédiatement")
    void clotureALaPremiereLecture() {
        OffresStages offre = offre(LocalDate.now());
        when(offreRepository.mettreAJour(any(OffresStages.class), anyInt()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OffresStages resultat = service.cloturerSiEcheance(offre);

        assertThat(resultat.getStatutOffre()).isEqualTo(StatutOffre.CLOTUREE);
        verify(offreRepository).mettreAJour(offre, 1);
    }

    @Test
    @DisplayName("Une offre non échue n'est pas modifiée")
    void laisseUneOffreNonEchue() {
        OffresStages offre = offre(LocalDate.now().plusDays(5));

        OffresStages resultat = service.cloturerSiEcheance(offre);

        assertThat(resultat).isSameAs(offre);
        assertThat(resultat.getStatutOffre()).isEqualTo(StatutOffre.PUBLIEE);
        verify(offreRepository, never()).mettreAJour(any(), anyInt());
    }

    @Test
    @DisplayName("En cas de conflit, la version stockée est renvoyée")
    void rechargeEnCasDeConflit() {
        OffresStages offre = offre(LocalDate.now());
        OffresStages rechargee = offre(LocalDate.now());
        when(offreRepository.mettreAJour(any(OffresStages.class), anyInt()))
                .thenThrow(new ConflitVersionException("OFF-1", 1, 2));
        when(offreRepository.trouverParId("OFF-1")).thenReturn(Optional.of(rechargee));

        OffresStages resultat = service.cloturerSiEcheance(offre);

        assertThat(resultat).isSameAs(rechargee);
    }
}








