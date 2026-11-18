package fonea.ped.useCase.useCaseOffres.UseCaseOffres.supprimerOffre;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffreImage;
import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.domain.Offres.StatutOffre;
import fonea.ped.domain.exceptions.SuppressionOffreImpossibleException;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreCompetenceRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreCritereRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreImageRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffrePrerequisRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreQualificationRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.useCase.useCaseOffres.ports.StockageImage;

/** Suppression d'une offre en Brouillon uniquement (RG-21). */
@Service
@Transactional
public class SupprimerOffreUseCase {

    private final OffreRepository offreRepository;
    private final OffreImageRepository offreImageRepository;
    private final StockageImage stockageImage;
    private final PublicationRepository publicationRepository;
    private final OffreCompetenceRepository offreCompetenceRepository;
    private final OffreCritereRepository offreCritereRepository;
    private final OffrePrerequisRepository offrePrerequisRepository;
    private final OffreQualificationRepository offreQualificationRepository;

    public SupprimerOffreUseCase(OffreRepository offreRepository,
                                 OffreImageRepository offreImageRepository,
                                 StockageImage stockageImage,
                                 PublicationRepository publicationRepository,
                                 OffreCompetenceRepository offreCompetenceRepository,
                                 OffreCritereRepository offreCritereRepository,
                                 OffrePrerequisRepository offrePrerequisRepository,
                                 OffreQualificationRepository offreQualificationRepository) {
        this.offreRepository = offreRepository;
        this.offreImageRepository = offreImageRepository;
        this.stockageImage = stockageImage;
        this.publicationRepository = publicationRepository;
        this.offreCompetenceRepository = offreCompetenceRepository;
        this.offreCritereRepository = offreCritereRepository;
        this.offrePrerequisRepository = offrePrerequisRepository;
        this.offreQualificationRepository = offreQualificationRepository;
    }

    public void executer(String idOffre, int version) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        if (offre.getStatutOffre() != StatutOffre.BROUILLON) {
            throw new SuppressionOffreImpossibleException(idOffre, offre.getStatutOffre());
        }
        OffreSupport.exigerVersion(offre, version);

        for (OffreImage image : offreImageRepository.trouverParOffre(idOffre)) {
            stockageImage.supprimer(image.getChemin());
            offreImageRepository.supprimer(image.getIdImage());
        }
        offreCompetenceRepository.supprimerParOffre(idOffre);
        offreCritereRepository.supprimerParOffre(idOffre);
        offrePrerequisRepository.supprimerParOffre(idOffre);
        offreQualificationRepository.supprimerParOffre(idOffre);
        for (Publication publication : publicationRepository.trouverParOffre(idOffre)) {
            publicationRepository.supprimer(publication.getIdPublication());
        }
        offreRepository.supprimer(idOffre);
    }
}
