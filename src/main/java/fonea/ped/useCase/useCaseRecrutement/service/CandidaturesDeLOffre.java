package fonea.ped.useCase.useCaseRecrutement.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.StatutCandidature;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;

/**
 * Candidatures rattachées à une offre, en passant par ses publications.
 *
 * <p>{@code CandidatureRepository.trouverParOffre} interroge en réalité
 * {@code idPublication} ; il faut donc résoudre les publications de l'offre
 * avant de charger les candidatures.</p>
 */
@Service
public class CandidaturesDeLOffre {

    private final PublicationRepository publicationRepository;
    private final CandidatureRepository candidatureRepository;

    public CandidaturesDeLOffre(PublicationRepository publicationRepository,
                                CandidatureRepository candidatureRepository) {
        this.publicationRepository = publicationRepository;
        this.candidatureRepository = candidatureRepository;
    }

    public List<Candidature> toutes(String idOffre) {
        List<Candidature> candidatures = new ArrayList<>();
        for (Publication publication : publicationRepository.trouverParOffre(idOffre)) {
            candidatures.addAll(
                    candidatureRepository.trouverParPublication(publication.getIdPublication()));
        }
        candidatures.sort(Comparator.comparing(Candidature::getIdCandidature));
        return candidatures;
    }

    public List<Candidature> enAttente(String idOffre) {
        return toutes(idOffre).stream()
                .filter(candidature -> candidature.getStatutCandidature()
                        == StatutCandidature.EN_ATTENTE)
                .toList();
    }
}
