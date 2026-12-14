package fonea.ped.usecase.offres;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.SuppressionOffreImpossibleException;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.StockageImage;
import fonea.ped.usecase.StockageOffres;

/** Suppression d'une offre en Brouillon uniquement (RG-21). */
@Service
@Transactional
public class SupprimerOffreUseCase {

    private final OffreRepository offreRepository;
    private final StockageImage stockageImage;
    private final PublicationRepository publicationRepository;
    private final StockageOffres stockageOffres;

    public SupprimerOffreUseCase(OffreRepository offreRepository,
                                 StockageImage stockageImage,
                                 PublicationRepository publicationRepository,
                                 StockageOffres stockageOffres) {
        this.offreRepository = offreRepository;
        this.stockageImage = stockageImage;
        this.publicationRepository = publicationRepository;
        this.stockageOffres = stockageOffres;
    }

    public void executer(String idOffre, int version) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        if (offre.getStatutOffre() != StatutOffre.BROUILLON) {
            throw new SuppressionOffreImpossibleException(idOffre, offre.getStatutOffre());
        }
        OffreSupport.exigerVersion(offre, version);

        for (OffreImage image : offreRepository.trouverImagesParOffre(idOffre)) {
            stockageImage.supprimer(image.getChemin());
            offreRepository.supprimerImage(image.getIdImage());
        }
        offreRepository.supprimerCompetencesParOffre(idOffre);
        offreRepository.supprimerCriteresParOffre(idOffre);
        offreRepository.supprimerPrerequisParOffre(idOffre);
        offreRepository.supprimerQualificationsParOffre(idOffre);
        for (Publication publication : publicationRepository.trouverParOffre(idOffre)) {
            publicationRepository.supprimer(publication.getIdPublication());
        }
        offreRepository.supprimer(idOffre);
        stockageOffres.supprimerRepertoireOffre(offre.getIntitule(), idOffre);
    }
}



