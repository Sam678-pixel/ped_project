package fonea.ped.usecase.offres;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.exceptions.ImageOffreIntrouvableException;
import fonea.ped.usecase.offres.OffreSupport;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.StockageImage;

/** Suppression d'une image de la galerie, avec renumÃ©rotation (RG-12, RG-20). */
@Service
@Transactional
public class SupprimerImageOffreUseCase {

    private final OffreRepository offreRepository;
    private final StockageImage stockageImage;

    public SupprimerImageOffreUseCase(OffreRepository offreRepository,
                                      StockageImage stockageImage) {
        this.offreRepository = offreRepository;
        this.stockageImage = stockageImage;
    }

    public void executer(String idOffre, String idImage, int version, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        offre.exigerModifiable();

        OffreImage image = offreRepository.trouverImageParId(idImage)
                .filter(candidate -> idOffre.equals(candidate.getIdOffre()))
                .orElseThrow(() -> new ImageOffreIntrouvableException(idImage));

        stockageImage.supprimer(image.getChemin());
        offreRepository.supprimerImage(idImage);
        reordonner(idOffre);

        int versionAttendue = offre.getVersion();
        offre.enregistrerModificationImage(idActeur);
        offreRepository.mettreAJour(offre, versionAttendue);
    }

    private void reordonner(String idOffre) {
        List<OffreImage> restantes = offreRepository.trouverImagesParOffre(idOffre);
        for (int i = 0; i < restantes.size(); i++) {
            OffreImage courante = restantes.get(i);
            if (courante.getOrdre() != i + 1) {
                offreRepository.mettreAJourOrdreImage(courante.getIdImage(), i + 1);
            }
        }
    }
}



