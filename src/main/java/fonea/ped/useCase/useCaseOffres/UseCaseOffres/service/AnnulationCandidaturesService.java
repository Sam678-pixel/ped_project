package fonea.ped.useCase.useCaseOffres.UseCaseOffres.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;

/**
 * Annulation des candidatures jusqu'à la présélection (RG-27).
 * Les sélections et mises en stage sont conservées : on annule, on ne supprime pas.
 */
@Service
public class AnnulationCandidaturesService {

    private final PublicationRepository publicationRepository;
    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;

    public AnnulationCandidaturesService(PublicationRepository publicationRepository,
                                         CandidatureRepository candidatureRepository,
                                         PreselectionRepository preselectionRepository) {
        this.publicationRepository = publicationRepository;
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
    }

    /** @return le nombre de candidatures passées à CADUQUE. */
    @Transactional
    public int annulerJusquaPreselection(String idOffre, String motif) {
        int annulees = 0;
        List<Publication> publications = publicationRepository.trouverParOffre(idOffre);
        for (Publication publication : publications) {
            for (Candidature candidature :
                    candidatureRepository.trouverParPublication(publication.getIdPublication())) {
                if (!estJusquaPreselection(candidature.getStatutCandidature())) {
                    continue;
                }
                candidature.marquerCaduque(motif);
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
