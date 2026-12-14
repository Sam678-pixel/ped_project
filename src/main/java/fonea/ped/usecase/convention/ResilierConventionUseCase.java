package fonea.ped.usecase.convention;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.MotifResiliation;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.entity.exceptions.ConventionDejaResilieeException;
import fonea.ped.entity.exceptions.ConventionIntrouvableException;
import fonea.ped.entity.exceptions.ConventionNonActiveException;
import fonea.ped.entity.exceptions.ConflitVersionException;
import fonea.ped.entity.exceptions.MotifObligatoireException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.MotifsCandidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.convention.MotifResiliationRepository;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;

/**
 * RÃ©siliation d'une convention (RG-04 et RG-06).
 *
 * <p>La rÃ©siliation enregistre le motif du rÃ©fÃ©rentiel, l'initiateur et une
 * prÃ©cision libre Ã©ventuelle. Elle s'applique ensuite aux offres liÃ©es :</p>
 * <ul>
 *   <li>offres PUBLIEE ou SUSPENDUE â†’ RETIREE ;</li>
 *   <li>offres CLOTUREE conservÃ©es en CLOTUREE ;</li>
 *   <li>candidatures jusqu'Ã  la prÃ©sÃ©lection â†’ CADUQUE ;</li>
 *   <li>prÃ©sÃ©lections correspondantes â†’ CADUQUE ;</li>
 *   <li>sÃ©lections et mises en stage maintenues ;</li>
 *   <li>aucune offre n'est supprimÃ©e.</li>
 * </ul>
 */
@Service
@Transactional
public class ResilierConventionUseCase {

    private final ConventionRepository conventionRepository;
    private final MotifResiliationRepository motifResiliationRepository;
    private final OffreRepository offreRepository;
    private final PublicationRepository publicationRepository;
    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;

    public ResilierConventionUseCase(ConventionRepository conventionRepository,
                                     MotifResiliationRepository motifResiliationRepository,
                                     OffreRepository offreRepository,
                                     PublicationRepository publicationRepository,
                                     CandidatureRepository candidatureRepository,
                                     PreselectionRepository preselectionRepository) {
        this.conventionRepository = conventionRepository;
        this.motifResiliationRepository = motifResiliationRepository;
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
    }

    public ResilierConventionResponse executer(ResilierConventionRequest request) {

        // 1. VÃ©rifier l'existence et l'Ã©tat de la convention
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

        // 2. Valider le motif du rÃ©fÃ©rentiel et l'initiateur (RG-04)
        if (request.getIdMotifResiliation() == null || request.getIdMotifResiliation().isBlank()) {
            throw new MotifObligatoireException();
        }
        MotifResiliation motif = motifResiliationRepository
                .trouverParId(request.getIdMotifResiliation())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Le motif de rÃ©siliation " + request.getIdMotifResiliation() + " n'existe pas."));

        if (request.getInitiateur() == null || request.getInitiateur().isBlank()) {
            throw new IllegalArgumentException("L'initiateur de la rÃ©siliation est obligatoire.");
        }

        String precision = request.getPrecision() != null && !request.getPrecision().isBlank()
                ? request.getPrecision().trim()
                : null;

        // 3. Appliquer RG-06 aux offres liÃ©es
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

        // 4. Enregistrer la rÃ©siliation et sa liaison au motif du rÃ©fÃ©rentiel
        String idResiliation = conventionRepository.prochainIdResiliation();
        Resiliation resiliation = convention.resilier(
                idResiliation, motif, request.getInitiateur(), precision);
        conventionRepository.sauvegarder(resiliation);
        conventionRepository.sauvegarder(
                new ResiliationMotif(resiliation.getIdResiliation(), motif.getIdMotifResiliation()));

        // 5. Mettre Ã  jour la convention
        conventionRepository.sauvegarder(convention);

        // 6. RÃ©ponse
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
     * Retire l'offre avec contrÃ´le de version (RG-19). En cas de modification
     * concurrente, l'offre est rechargÃ©e une fois avant la nouvelle tentative.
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
     * Annule les candidatures encore en amont de la sÃ©lection, ainsi que leurs
     * prÃ©sÃ©lections. Les candidatures SELECTIONNEE ou VALIDEE sont conservÃ©es
     * (RG-06 et RG-27).
     *
     * @return le nombre de candidatures passÃ©es Ã  CADUQUE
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




