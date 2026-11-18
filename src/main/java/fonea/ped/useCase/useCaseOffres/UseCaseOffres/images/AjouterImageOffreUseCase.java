package fonea.ped.useCase.useCaseOffres.UseCaseOffres.images;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffreImage;
import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.exceptions.ImagesOffreLimiteException;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreImageRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.StockageImage;

/** Ajout d'une image à la galerie d'une offre (RG-12, RG-20). */
@Service
@Transactional
public class AjouterImageOffreUseCase {

    public static final int MAX_IMAGES = 5;

    private final OffreRepository offreRepository;
    private final OffreImageRepository offreImageRepository;
    private final StockageImage stockageImage;

    public AjouterImageOffreUseCase(OffreRepository offreRepository,
                                    OffreImageRepository offreImageRepository,
                                    StockageImage stockageImage) {
        this.offreRepository = offreRepository;
        this.offreImageRepository = offreImageRepository;
        this.stockageImage = stockageImage;
    }

    public OffreImage executer(String idOffre, int version, String nomFichier,
                               byte[] contenu, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        offre.exigerModifiable();

        int existantes = offreImageRepository.compterParOffre(idOffre);
        if (existantes >= MAX_IMAGES) {
            throw new ImagesOffreLimiteException(idOffre);
        }

        String idImage = offreImageRepository.prochainId();
        String chemin = stockageImage.stocker(idOffre, idImage, nomFichier, contenu);
        OffreImage image = new OffreImage(
                idImage, chemin, LocalDateTime.now(), existantes + 1, idOffre);
        offreImageRepository.sauvegarder(image);

        int versionAttendue = offre.getVersion();
        offre.enregistrerModificationImage(idActeur);
        offreRepository.mettreAJour(offre, versionAttendue);
        return image;
    }
}
