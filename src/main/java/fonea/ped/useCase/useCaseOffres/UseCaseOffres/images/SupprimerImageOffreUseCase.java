package fonea.ped.useCase.useCaseOffres.UseCaseOffres.images;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.Offres.OffreImage;
import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.exceptions.ImageOffreIntrouvableException;
import fonea.ped.useCase.useCaseOffres.UseCaseOffres.service.OffreSupport;
import fonea.ped.useCase.useCaseOffres.ports.OffreImageRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.StockageImage;

/** Suppression d'une image de la galerie, avec renumérotation (RG-12, RG-20). */
@Service
@Transactional
public class SupprimerImageOffreUseCase {

    private final OffreRepository offreRepository;
    private final OffreImageRepository offreImageRepository;
    private final StockageImage stockageImage;

    public SupprimerImageOffreUseCase(OffreRepository offreRepository,
                                      OffreImageRepository offreImageRepository,
                                      StockageImage stockageImage) {
        this.offreRepository = offreRepository;
        this.offreImageRepository = offreImageRepository;
        this.stockageImage = stockageImage;
    }

    public void executer(String idOffre, String idImage, int version, String idActeur) {
        OffresStages offre = OffreSupport.charger(offreRepository, idOffre);
        OffreSupport.exigerVersion(offre, version);
        offre.exigerModifiable();

        OffreImage image = offreImageRepository.trouverParId(idImage)
                .filter(candidate -> idOffre.equals(candidate.getIdOffre()))
                .orElseThrow(() -> new ImageOffreIntrouvableException(idImage));

        stockageImage.supprimer(image.getChemin());
        offreImageRepository.supprimer(idImage);
        reordonner(idOffre);

        int versionAttendue = offre.getVersion();
        offre.enregistrerModificationImage(idActeur);
        offreRepository.mettreAJour(offre, versionAttendue);
    }

    private void reordonner(String idOffre) {
        List<OffreImage> restantes = offreImageRepository.trouverParOffre(idOffre);
        for (int i = 0; i < restantes.size(); i++) {
            OffreImage courante = restantes.get(i);
            if (courante.getOrdre() != i + 1) {
                offreImageRepository.mettreAJourOrdre(courante.getIdImage(), i + 1);
            }
        }
    }
}
