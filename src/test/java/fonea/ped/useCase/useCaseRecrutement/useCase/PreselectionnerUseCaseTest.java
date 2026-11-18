package fonea.ped.useCase.useCaseRecrutement.useCase;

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

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.CandidatureHorsLotException;
import fonea.ped.domain.exceptions.OffreNonClotureeException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.ServiceClotureOffres;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;

class PreselectionnerUseCaseTest {

    private final CandidatureRepository candidatureRepository = mock(CandidatureRepository.class);
    private final PreselectionRepository preselectionRepository = mock(PreselectionRepository.class);
    private final LotPreselectionRepository lotPreselectionRepository = mock(LotPreselectionRepository.class);
    private final PublicationRepository publicationRepository = mock(PublicationRepository.class);
    private final OffreRepository offreRepository = mock(OffreRepository.class);

    private PreselectionnerUseCase useCase;

    @BeforeEach
    void initialiser() {
        useCase = new PreselectionnerUseCase(
                candidatureRepository,
                preselectionRepository,
                lotPreselectionRepository,
                publicationRepository,
                offreRepository,
                new ServiceClotureOffres(offreRepository));
    }

    private void preparerCandidature() {
        List<Document> documents = List.of(
                new Document("DOC-CV", "cv.pdf", "D1", "CV"),
                new Document("DOC-ID", "cni.pdf", "D1", "IDENTITE"),
                new Document("DOC-DIP", "diplome.pdf", "D1", "DIPLOME"),
                new Document("DOC-REC", "recepisse.pdf", "D1", "RECEPISSE"),
                new Document("DOC-PHO", "photo.jpg", "D1", "PHOTO"));
        when(candidatureRepository.trouverParId("CAND-1")).thenReturn(Optional.of(
                new Candidature("CAND-1", LocalDate.now(), StatutCandidature.EN_ATTENTE,
                        "DIP-1", "PUB-1", documents)));
        when(publicationRepository.trouverParId("PUB-1")).thenReturn(Optional.of(
                new Publication("PUB-1", LocalDate.now(), LocalDate.now(), "AG-1", "OFF-1")));
        when(preselectionRepository.prochainId()).thenReturn("PRE-1");
        when(preselectionRepository.sauvegarder(any(Preselection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static OffresStages offre(StatutOffre statut) {
        return new OffresStages("OFF-1", "Stage", "Description", "Bujumbura", 3,
                statut, 1, "POSTE", "DOMAINE", "CONV", LocalDate.now().plusMonths(1), 1,
                "AG-1", null, null, null, null, null, null, false);
    }

    @Test
    @DisplayName("La preselection est refusee avant la cloture de l'offre (RG-30)")
    void refuseOffreNonCloturee() {
        preparerCandidature();
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.PUBLIEE)));

        assertThatThrownBy(() -> useCase.executer(
                new PreselectionnerRequest("CAND-1", "AG-1")))
                .isInstanceOf(OffreNonClotureeException.class);

        verify(preselectionRepository, never()).sauvegarder(any());
    }

    @Test
    @DisplayName("Une candidature hors du lot de l'agent est refusee (RG-31)")
    void refuseCandidatureHorsLot() {
        preparerCandidature();
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.CLOTUREE)));
        when(lotPreselectionRepository.trouverParCandidature("CAND-1"))
                .thenReturn(Optional.of(new LotPreselection("LOT-1", "OFF-1", "AG-2",
                        1, List.of("CAND-1"))));

        assertThatThrownBy(() -> useCase.executer(
                new PreselectionnerRequest("CAND-1", "AG-1")))
                .isInstanceOf(CandidatureHorsLotException.class);
    }

    @Test
    @DisplayName("L'agent preselectionne une candidature de son lot")
    void preselectionneDansSonLot() {
        preparerCandidature();
        when(offreRepository.trouverParId("OFF-1"))
                .thenReturn(Optional.of(offre(StatutOffre.CLOTUREE)));
        LotPreselection lot = new LotPreselection("LOT-1", "OFF-1", "AG-1",
                1, List.of("CAND-1"));
        when(lotPreselectionRepository.trouverParCandidature("CAND-1"))
                .thenReturn(Optional.of(lot));
        when(lotPreselectionRepository.sauvegarder(any(LotPreselection.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PreselectionnerResponse resultat = useCase.executer(
                new PreselectionnerRequest("CAND-1", "AG-1"));

        assertThat(resultat.getIdCandidature()).isEqualTo("CAND-1");
        assertThat(lot.getStatut().name()).isEqualTo("EN_COURS");
        verify(lotPreselectionRepository).sauvegarder(lot);
    }
}
