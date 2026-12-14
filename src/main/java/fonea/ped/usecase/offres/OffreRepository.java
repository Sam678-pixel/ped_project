package fonea.ped.usecase.offres;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.OffreCompetence;
import fonea.ped.entity.Offres.OffreCritere;
import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffrePrerequis;
import fonea.ped.entity.Offres.OffreQualification;
import fonea.ped.entity.Offres.OffresStages;

/**
 * Port unique de persistance de l'objet métier « offre ».
 *
 * <p>Regroupe l'offre de stage et ses éléments rattachés : images,
 * compétences, critères, prérequis et qualifications. Les méthodes des
 * sous-objets sont suffixées pour lever toute ambiguïté.
 */
public interface OffreRepository {

    // ==================== OffresStages ====================

    OffresStages sauvegarder(OffresStages offre);

    /**
     * Mise à jour avec contrôle de concurrence optimiste (RG-19/RG-20).
     *
     * @param versionAttendue version lue avant la modification
     * @throws fonea.ped.entity.exceptions.ConflitVersionException si la version stockée diffère
     */
    OffresStages mettreAJour(OffresStages offre, int versionAttendue);

    Optional<OffresStages> trouverParId(String idOffre);

    List<OffresStages> trouverToutes();

    List<OffresStages> trouverParConvention(String idConvention);

    /** Offres à clôturer à la date donnée (RG-18). */
    List<OffresStages> trouverACloturer(LocalDate date);

    boolean existeParId(String idOffre);

    String prochainId();

    List<OffresStages> offrePubliees();

    void supprimer(String idOffre);

    // ==================== OffreImage ====================

    OffreImage sauvegarder(OffreImage image);

    Optional<OffreImage> trouverImageParId(String idImage);

    List<OffreImage> trouverImagesParOffre(String idOffre);

    int compterImagesParOffre(String idOffre);

    void mettreAJourOrdreImage(String idImage, int ordre);

    void supprimerImage(String idImage);

    void supprimerImagesParOffre(String idOffre);

    String prochainIdImage();

    // ==================== OffreCompetence ====================

    OffreCompetence sauvegarder(OffreCompetence liaison);

    List<OffreCompetence> trouverCompetencesParOffre(String idOffre);

    void supprimerCompetencesParOffre(String idOffre);

    String prochainIdCompetence();

    // ==================== OffreCritere ====================

    OffreCritere sauvegarder(OffreCritere liaison);

    List<OffreCritere> trouverCriteresParOffre(String idOffre);

    List<OffreCritere> trouverCriteresParCritere(String idCritere);

    void supprimerCriteresParOffre(String idOffre);

    String prochainIdCritere();

    // ==================== OffrePrerequis ====================

    OffrePrerequis sauvegarder(OffrePrerequis liaison);

    List<OffrePrerequis> trouverPrerequisParOffre(String idOffre);

    void supprimerPrerequisParOffre(String idOffre);

    String prochainIdPrerequis();

    // ==================== OffreQualification ====================

    OffreQualification sauvegarder(OffreQualification liaison);

    List<OffreQualification> trouverQualificationsParOffre(String idOffre);

    void supprimerQualificationsParOffre(String idOffre);

    String prochainIdQualification();
}

