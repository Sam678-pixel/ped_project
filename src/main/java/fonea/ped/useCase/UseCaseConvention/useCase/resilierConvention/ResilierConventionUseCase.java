package fonea.ped.useCase.UseCaseConvention.useCase.resilierConvention;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.MotifResiliation;
import fonea.ped.domain.convention.model.Resiliation;
import fonea.ped.domain.convention.model.ResiliationMotif;
import fonea.ped.domain.convention.model.StatutConvention;
import fonea.ped.domain.exceptions.ConventionDejaResilieeException;
import fonea.ped.domain.exceptions.ConventionIntrouvableException;
import fonea.ped.domain.exceptions.ConventionNonActiveException;
import fonea.ped.domain.exceptions.ConflitVersionException;
import fonea.ped.domain.exceptions.MotifObligatoireException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.MotifsCandidature;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.UseCaseConvention.ports.MotifResiliationRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ResiliationMotifRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ResiliationRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;

/**
 * Résiliation d'une convention (RG-04 et RG-06).
 *
 * <p>La résiliation enregistre le motif du référentiel, l'initiateur et une
 * précision libre éventuelle. Elle s'applique ensuite aux offres liées :</p>
 * <ul>
 *   <li>offres PUBLIEE ou SUSPENDUE → RETIREE ;</li>
 *   <li>offres CLOTUREE conservées en CLOTUREE ;</li>
 *   <li>candidatures jusqu'à la présélection → CADUQUE ;</li>
 *   <li>présélections correspondantes → CADUQUE ;</li>
 *   <li>sélections et mises en stage maintenues ;</li>
 *   <li>aucune offre n'est supprimée.</li>
 * </ul>
 */
@Service
@Transactional
public class ResilierConventionUseCase {

    private final ConventionRepository conventionRepository;
    private final ResiliationRepository resiliationRepository;
    private final MotifResiliationRepository motifResiliationRepository;
    private final ResiliationMotifRepository resiliationMotifRepository;
    private final OffreRepository offreRepository;
    private final PublicationRepository publicationRepository;
    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;

    public ResilierConventionUseCase(ConventionRepository conventionRepository,
                                     ResiliationRepository resiliationRepository,
                                     MotifResiliationRepository motifResiliationRepository,
                                     ResiliationMotifRepository resiliationMotifRepository,
                                     OffreRepository offreRepository,
                                     PublicationRepository publicationRepository,
                                     CandidatureRepository candidatureRepository,
                                     PreselectionRepository preselectionRepository) {
        this.conventionRepository = conventionRepository;
        this.resiliationRepository = resiliationRepository;
        this.motifResiliationRepository = motifResiliationRepository;
        this.resiliationMotifRepository = resiliationMotifRepository;
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
    }

    public ResilierConventionResponse executer(ResilierConventionRequest request) {

        // 1. Vérifier l'existence et l'état de la convention
        Convention convention = conventionRepository.trouverParId(request.getIdConvention())
                .orElseThrow(() -> new ConventionIntrouvableException(request.getIdConvention()));

        if (convention.getStatutConvention() == StatutConvention.RESILIEE) {
            throw new ConventionDejaResilieeException(convention.getIdConvention());
        }
        if (convention.getStatutConvention() != StatutConvention.ACTIVE) {
            throw new ConventionNonActiveException(
                    convention.getIdConvention(),
                    convention.getStatutConvention().name()
            );
        }

        // 2. Valider le motif du référentiel et l'initiateur (RG-04)
        if (request.getIdMotifResiliation() == null || request.getIdMotifResiliation().isBlank()) {
            throw new MotifObligatoireException();
        }
        MotifResiliation motif = motifResiliationRepository
                .trouverParId(request.getIdMotifResiliation())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Le motif de résiliation " + request.getIdMotifResiliation() + " n'existe pas."));

        if (request.getInitiateur() == null || request.getInitiateur().isBlank()) {
            throw new IllegalArgumentException("L'initiateur de la résiliation est obligatoire.");
        }

        String precision = request.getPrecision() != null && !request.getPrecision().isBlank()
                ? request.getPrecision().trim()
                : null;

        // 3. Appliquer RG-06 aux offres liées
        List<String> idsOffresAnnulees = new ArrayList<>();
        int candidaturesAnnulees = 0;
        List<OffresStages> offres = offreRepository.trouverParConvention(convention.getIdConvention());
        for (OffresStages offre : offres) {
            if (offre.getStatutOffre() == StatutOffre.PUBLIEE
                    || offre.getStatutOffre() == StatutOffre.SUSPENDUE) {
                retirerOffre(offre, request.getInitiateur());
                idsOffresAnnulees.add(offre.getIdOffre());
            }
            candidaturesAnnulees += annulerCandidaturesJusquaPreselection(offre);
        }

        // 4. Enregistrer la résiliation et sa liaison au motif du référentiel
        String idResiliation = resiliationRepository.prochainId();
        Resiliation resiliation = convention.resilier(
                idResiliation, motif, request.getInitiateur(), precision);
        resiliationRepository.sauvegarder(resiliation);
        resiliationMotifRepository.sauvegarder(
                new ResiliationMotif(resiliation.getIdResiliation(), motif.getIdMotifResiliation()));

        // 5. Mettre à jour la convention
        conventionRepository.sauvegarder(convention);

        // 6. Réponse
        return new ResilierConventionResponse(
                resiliation.getIdResiliation(),
                convention.getIdConvention(),
                resiliation.getDateResiliation(),
                resiliation.getInitiateur(),
                resiliation.getMotifResiliation(),
                resiliation.getPrecision(),
                idsOffresAnnulees,
                candidaturesAnnulees
        );
    }

    /**
     * Retire l'offre avec contrôle de version (RG-19). En cas de modification
     * concurrente, l'offre est rechargée une fois avant la nouvelle tentative.
     */
    private void retirerOffre(OffresStages offre, String initiateur) {
        int versionAttendue = offre.getVersion();
        offre.retirer(initiateur);
        try {
            offreRepository.mettreAJour(offre, versionAttendue);
        } catch (ConflitVersionException conflit) {
            OffresStages rechargee = offreRepository.trouverParId(offre.getIdOffre())
                    .orElse(offre);
            if (rechargee.getStatutOffre() == StatutOffre.PUBLIEE
                    || rechargee.getStatutOffre() == StatutOffre.SUSPENDUE) {
                int versionRechargee = rechargee.getVersion();
                rechargee.retirer(initiateur);
                offreRepository.mettreAJour(rechargee, versionRechargee);
            }
        }
    }

    /**
     * Annule les candidatures encore en amont de la sélection, ainsi que leurs
     * présélections. Les candidatures SELECTIONNEE ou VALIDEE sont conservées
     * (RG-06 et RG-27).
     *
     * @return le nombre de candidatures passées à CADUQUE
     */
    private int annulerCandidaturesJusquaPreselection(OffresStages offre) {
        int annulees = 0;
        List<Publication> publications = publicationRepository.trouverParOffre(offre.getIdOffre());
        for (Publication publication : publications) {
            List<Candidature> candidatures =
                    candidatureRepository.trouverParPublication(publication.getIdPublication());
            for (Candidature candidature : candidatures) {
                if (!estJusquaPreselection(candidature.getStatutCandidature())) {
                    continue;
                }
                candidature.marquerCaduque(MotifsCandidature.CONVENTION_RESILIEE);
                candidatureRepository.sauvegarder(candidature);
                annulees++;

                for (Preselection preselection :
                        preselectionRepository.trouverParCandidature(candidature.getIdCandidature())) {
                    preselection.changerStatut(StatutCandidature.CADUQUE);
                    preselectionRepository.sauvegarder(preselection);
                }
            }
        }
        return annulees;
    }

    private static boolean estJusquaPreselection(StatutCandidature statut) {
        return statut == StatutCandidature.EN_ATTENTE
                || statut == StatutCandidature.PRESELECTIONNEE;
    }
}
