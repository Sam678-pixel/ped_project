package fonea.ped.test;

import fonea.ped.usecase.convention.CreerConventionRequest;
import fonea.ped.usecase.convention.CreerConventionUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Programme;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.convention.model.TypeConvention;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.parametres.ProgrammeRepository;
import fonea.ped.usecase.StockagePdf;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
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

class CreerConventionUseCaseTest {

    private static final byte[] PDF =
            "%PDF-1.4\ncontenu signe".getBytes(StandardCharsets.UTF_8);

    private final ConventionRepository conventionRepository = mock(ConventionRepository.class);
    private final ProgrammeRepository programmeRepository = mock(ProgrammeRepository.class);
    private final EntrepriseRepository entrepriseRepository = mock(EntrepriseRepository.class);
    private final StockagePdf stockagePdf = mock(StockagePdf.class);
    private final CreerConventionUseCase useCase = new CreerConventionUseCase(
            conventionRepository, programmeRepository, entrepriseRepository, stockagePdf);

    private CreerConventionRequest request(byte[] contenu) {
        return new CreerConventionRequest(
                LocalDate.now().plusDays(1),
                10.0,
                5.0,
                "ENT-1",
                new TypeConvention("TYP_STAGE"),
                "PRG-1",
                contenu,
                "convention-signee.pdf");
    }

    private void preparerReferences() {
        when(programmeRepository.trouverParId("PRG-1"))
                .thenReturn(java.util.Optional.of(new Programme("PRG-1", "PED", "STAGE")));
        when(entrepriseRepository.existeParId("ENT-1")).thenReturn(true);
        when(conventionRepository.prochainId()).thenReturn("CNV-1");
    }

    @Test
    @DisplayName("Le PDF signe est stocke et la convention est ACTIVE des l'enregistrement")
    void creeUneConventionAvecPdf() {
        preparerReferences();
        when(stockagePdf.stocker(eq("CNV-1"), eq("convention-signee.pdf"), any()))
                .thenReturn(new StockagePdf.FichierStocke(
                        "storage/conventions/CNV-1.pdf", "hash-1"));

        CreerConventionResponse response = useCase.executer(request(PDF));

        assertThat(response.getIdConvention()).isEqualTo("CNV-1");
        assertThat(response.getStatut()).isEqualTo(StatutConvention.ACTIVE);
        assertThat(response.getHashPdf()).isEqualTo("hash-1");

        ArgumentCaptor<Convention> captor = ArgumentCaptor.forClass(Convention.class);
        verify(conventionRepository).sauvegarder(captor.capture());
        Convention sauvee = captor.getValue();
        assertThat(sauvee.getStatutConvention()).isEqualTo(StatutConvention.ACTIVE);
        assertThat(sauvee.getCheminPdf()).isEqualTo("storage/conventions/CNV-1.pdf");
        assertThat(sauvee.getHashPdf()).isEqualTo("hash-1");
        assertThat(sauvee.getIdEntreprise()).isEqualTo("ENT-1");
    }

    @Test
    @DisplayName("Un PDF absent est refuse (RG-02 et RG-03)")
    void refuseUneConventionSansPdf() {
        assertThatThrownBy(() -> useCase.executer(request(null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF");

        verify(stockagePdf, never()).stocker(any(), any(), any());
        verify(conventionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Un fichier qui n'est pas un PDF est refuse")
    void refuseUnFichierNonPdf() {
        assertThatThrownBy(() -> useCase.executer(
                request("pas un pdf".getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF");

        verify(stockagePdf, never()).stocker(any(), any(), any());
        verify(conventionRepository, never()).sauvegarder(any());
    }
}









