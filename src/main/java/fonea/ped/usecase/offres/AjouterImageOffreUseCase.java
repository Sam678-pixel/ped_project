package fonea.ped.usecase.offres;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.exceptions.ImagesOffreLimiteException;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageImage;

/** Ajout d'une image Ã  la galerie d'une offre (RG-12, RG-20). */
@Service
@Transactional
public class AjouterImageOffreUseCase {

    public static final int MAX_IMAGES = 5;

    private final OffreRepository offreRepository;
    private final StockageImage stockageImage;

    public AjouterImageOffreUseCase(OffreRepository offreRepository,
                                    StockageImage stockageImage) {
        this.offreRepository = offreRepository;
        this.stockageImage = stockageImage;
    }

    public OffreImage executer(String idOffre, int version, String nomFichier,
                               byte[] contenu, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        offre.exigerModifiable();

        int existantes = offreRepository.compterImagesParOffre(idOffre);
        if (existantes >= MAX_IMAGES) {
            throw new ImagesOffreLimiteException(idOffre);
        }

        String idImage = offreRepository.prochainIdImage();
        String chemin = stockageImage.stocker(idOffre, idImage, nomFichier, contenu);
        OffreImage image = new OffreImage(
                idImage, chemin, LocalDateTime.now(), existantes + 1, idOffre);
        offreRepository.sauvegarder(image);

        int versionAttendue = offre.getVersion();
        offre.enregistrerModificationImage(idActeur);
        offreRepository.mettreAJour(offre, versionAttendue);
        return image;
    }
}



