package fonea.ped.interfaceAdapter.controller;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.entity.Offres.StatutOffre;
import fonea.ped.entity.exceptions.ImageOffreIntrouvableException;
import fonea.ped.entity.exceptions.OffreIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.infrastructure.securite.AgentFoneaCourant;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapter.controller.ApiDtos;
import fonea.ped.usecase.ChaineRecrutement;
import fonea.ped.usecase.offres.CreerOffreRequest;
import fonea.ped.usecase.offres.CreerOffreResponse;
import fonea.ped.usecase.offres.CreerOffreUseCase;
import fonea.ped.usecase.offres.AjouterImageOffreUseCase;
import fonea.ped.usecase.offres.SupprimerImageOffreUseCase;
import fonea.ped.usecase.offres.ModifierOffreRequest;
import fonea.ped.usecase.offres.ModifierOffreUseCase;
import fonea.ped.usecase.offres.RetirerOffreUseCase;
import fonea.ped.usecase.offres.ServiceClotureOffres;
import fonea.ped.usecase.offres.SoumettreOffreUseCase;
import fonea.ped.usecase.offres.SupprimerOffreUseCase;
import fonea.ped.usecase.offres.SuspendreOffreUseCase;
import fonea.ped.usecase.offres.ValiderOffreRequest;
import fonea.ped.usecase.offres.ValiderOffreResponse;
import fonea.ped.usecase.offres.ValiderOffreUseCase;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
import fonea.ped.usecase.StockageImage;
import fonea.ped.usecase.candidature.CandidatureRepository;

/**
 * API des offres de stage.
 *
 * <p>Le workflow suit ped1.md : crÃ©ation par un agent publication (Brouillon),
 * soumission, validation par le Directeur de la Publication, suspension,
 * retrait et clÃ´ture automatique. La visibilitÃ© est filtrÃ©e selon RG-14.</p>
 */
@RestController
@RequestMapping("/api/offres")
public class OffreController {

    private final CreerOffreUseCase creerOffreUseCase;
    private final ModifierOffreUseCase modifierOffreUseCase;
    private final SoumettreOffreUseCase soumettreOffreUseCase;
    private final ValiderOffreUseCase validerOffreUseCase;
    private final SuspendreOffreUseCase suspendreOffreUseCase;
    private final RetirerOffreUseCase retirerOffreUseCase;
    private final SupprimerOffreUseCase supprimerOffreUseCase;
    private final AjouterImageOffreUseCase ajouterImageOffreUseCase;
    private final SupprimerImageOffreUseCase supprimerImageOffreUseCase;
    private final ServiceClotureOffres serviceClotureOffres;

    private final OffreRepository offreRepository;
    private final PublicationRepository publicationRepository;
    private final CandidatureRepository candidatureRepository;
    private final StockageImage stockageImage;

    private final ChaineRecrutement chaineRecrutement;
    private final AgentFoneaCourant agentFoneaCourant;
    private final UtilisateurCourant utilisateurCourant;

    public OffreController(CreerOffreUseCase creerOffreUseCase,
                           ModifierOffreUseCase modifierOffreUseCase,
                           SoumettreOffreUseCase soumettreOffreUseCase,
                           ValiderOffreUseCase validerOffreUseCase,
                           SuspendreOffreUseCase suspendreOffreUseCase,
                           RetirerOffreUseCase retirerOffreUseCase,
                           SupprimerOffreUseCase supprimerOffreUseCase,
                           AjouterImageOffreUseCase ajouterImageOffreUseCase,
                           SupprimerImageOffreUseCase supprimerImageOffreUseCase,
                           ServiceClotureOffres serviceClotureOffres,
                           OffreRepository offreRepository,
                           PublicationRepository publicationRepository,
                           CandidatureRepository candidatureRepository,
                           StockageImage stockageImage,
                           ChaineRecrutement chaineRecrutement,
                           AgentFoneaCourant agentFoneaCourant,
                           UtilisateurCourant utilisateurCourant) {
        this.creerOffreUseCase = creerOffreUseCase;
        this.modifierOffreUseCase = modifierOffreUseCase;
        this.soumettreOffreUseCase = soumettreOffreUseCase;
        this.validerOffreUseCase = validerOffreUseCase;
        this.suspendreOffreUseCase = suspendreOffreUseCase;
        this.retirerOffreUseCase = retirerOffreUseCase;
        this.supprimerOffreUseCase = supprimerOffreUseCase;
        this.ajouterImageOffreUseCase = ajouterImageOffreUseCase;
        this.supprimerImageOffreUseCase = supprimerImageOffreUseCase;
        this.serviceClotureOffres = serviceClotureOffres;
        this.offreRepository = offreRepository;
        this.publicationRepository = publicationRepository;
        this.candidatureRepository = candidatureRepository;
        this.stockageImage = stockageImage;
        this.chaineRecrutement = chaineRecrutement;
        this.agentFoneaCourant = agentFoneaCourant;
        this.utilisateurCourant = utilisateurCourant;
    }

    // ==================== Consultation ====================

    /**
     * Liste les offres visibles.
     *
     * @param statut filtre facultatif sur le statut (par exemple
     *               {@code EN_ATTENTE} pour l'Ã©cran de validation)
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PERM_OFFRE_CONSULTER')")
    public List<ApiDtos.OffreVue> lister(@RequestParam(required = false) String statut) {
        StatutOffre filtre = lireStatut(statut);
        return offreRepository.trouverToutes().stream()
                .map(serviceClotureOffres::cloturerSiEcheance)
                .filter(this::estVisible)
                .filter(offre -> filtre == null || filtre == offre.getStatutOffre())
                .sorted(Comparator.comparing(OffresStages::getIntitule,
                        Comparator.nullsLast(String::compareToIgnoreCase)))
                .map(OffreController::vue)
                .toList();
    }

    /** Convertit le paramÃ¨tre {@code statut} en enum, en tolÃ©rant la casse. */
    private static StatutOffre lireStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return null;
        }
        try {
            return StatutOffre.valueOf(statut.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Statut d'offre inconnu : " + statut + ".");
        }
    }

    @GetMapping("/{idOffre}")
    @PreAuthorize("hasAuthority('PERM_OFFRE_CONSULTER')")
    public ApiDtos.OffreVue consulter(@PathVariable String idOffre) {
        return vue(chargerVisible(idOffre));
    }

    // ==================== Cycle de vie ====================

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_OFFRE_CREER')")
    public CreerOffreResponse creer(@RequestBody ApiDtos.CreerOffre corps) {
        CreerOffreRequest requete = new CreerOffreRequest(
                corps.intitule(),
                corps.description(),
                corps.villeStage(),
                corps.duree(),
                corps.nbrePlaces(),
                corps.dateCloture(),
                corps.idConvention(),
                corps.idDomaine(),
                corps.idPoste(),
                corps.idMetier(),
                corps.idSecteur(),
                corps.idEntreprise(),
                corps.idsCompetences(),
                corps.idsCriteres(),
                corps.idsPrerequis(),
                corps.idsQualifications());

        return creerOffreUseCase.executer(requete, utilisateurCourant.id());
    }

    @PutMapping("/{idOffre}")
    @PreAuthorize("hasAuthority('PERM_OFFRE_MODIFIER')")
    public ApiDtos.OffreVue modifier(@PathVariable String idOffre,
                                     @RequestBody ApiDtos.ModifierOffre corps) {
        chargerVisible(idOffre);
        ModifierOffreRequest requete = new ModifierOffreRequest(
                idOffre,
                corps.version(),
                corps.intitule(),
                corps.description(),
                corps.villeStage(),
                corps.duree(),
                corps.nbrePlaces(),
                corps.idConvention(),
                corps.idDomaine(),
                corps.idPoste(),
                corps.dateCloture(),
                corps.idsCompetences(),
                corps.idsCriteres(),
                corps.idsPrerequis(),
                corps.idsQualifications());
        return vue(modifierOffreUseCase.executer(requete, utilisateurCourant.id()));
    }

    @PostMapping("/{idOffre}/soumettre")
    @PreAuthorize("hasAuthority('PERM_OFFRE_SOUMETTRE')")
    public ApiDtos.OffreVue soumettre(@PathVariable String idOffre,
                                      @RequestBody ApiDtos.ActionOffre corps) {
        chargerVisible(idOffre);
        return vue(soumettreOffreUseCase.executer(
                idOffre, corps.version(), utilisateurCourant.id()));
    }

    @PostMapping("/{idOffre}/valider")
    @PreAuthorize("hasAuthority('PERM_OFFRE_VALIDER')")
    public ValiderOffreResponse valider(@PathVariable String idOffre,
                                        @RequestBody ApiDtos.ValiderOffre corps) {
        chargerVisible(idOffre);
        String idAgent = agentFoneaCourant.idObligatoire();
        return validerOffreUseCase.executer(new ValiderOffreRequest(
                idOffre, corps.version(), utilisateurCourant.id(),
                idAgent, corps.dateCloture()));
    }

    @PostMapping("/{idOffre}/suspendre")
    @PreAuthorize("hasAuthority('PERM_OFFRE_SUSPENDRE')")
    public ApiDtos.OffreVue suspendre(@PathVariable String idOffre,
                                      @RequestBody ApiDtos.ActionOffre corps) {
        chargerVisible(idOffre);
        return vue(suspendreOffreUseCase.executer(
                idOffre, corps.version(), utilisateurCourant.id()));
    }

    @PostMapping("/{idOffre}/retirer")
    @PreAuthorize("hasAuthority('PERM_OFFRE_RETIRER')")
    public ApiDtos.RetraitOffreVue retirer(@PathVariable String idOffre,
                                           @RequestBody ApiDtos.ActionOffre corps) {
        chargerVisible(idOffre);
        RetirerOffreUseCase.RetirerOffreResultat resultat =
                retirerOffreUseCase.executer(idOffre, corps.version(), utilisateurCourant.id());
        return new ApiDtos.RetraitOffreVue(
                resultat.offre().getIdOffre(),
                resultat.offre().getStatutOffre().name(),
                resultat.offre().getVersion(),
                resultat.candidaturesAnnulees());
    }

    @DeleteMapping("/{idOffre}")
    @PreAuthorize("hasAuthority('PERM_OFFRE_SUPPRIMER')")
    public ResponseEntity<Void> supprimer(@PathVariable String idOffre,
                                          @RequestParam int version) {
        chargerVisible(idOffre);
        supprimerOffreUseCase.executer(idOffre, version);
        return ResponseEntity.noContent().build();
    }

    // ==================== Galerie d'images (RG-12) ====================

    @GetMapping("/{idOffre}/images")
    @PreAuthorize("hasAuthority('PERM_OFFRE_CONSULTER')")
    public List<ApiDtos.OffreImageVue> listerImages(@PathVariable String idOffre) {
        chargerVisible(idOffre);
        return offreRepository.trouverImagesParOffre(idOffre).stream()
                .map(OffreController::vueImage)
                .toList();
    }

    @PostMapping(value = "/{idOffre}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PERM_OFFRE_MODIFIER')")
    public ApiDtos.OffreImageVue ajouterImage(@PathVariable String idOffre,
                                              @RequestParam int version,
                                              @RequestParam("fichier") MultipartFile fichier) {
        chargerVisible(idOffre);
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire l'image fournie.", e);
        }
        OffreImage image = ajouterImageOffreUseCase.executer(
                idOffre, version, fichier.getOriginalFilename(), contenu,
                utilisateurCourant.id());
        return vueImage(image);
    }

    @DeleteMapping("/{idOffre}/images/{idImage}")
    @PreAuthorize("hasAuthority('PERM_OFFRE_MODIFIER')")
    public ResponseEntity<Void> supprimerImage(@PathVariable String idOffre,
                                               @PathVariable String idImage,
                                               @RequestParam int version) {
        chargerVisible(idOffre);
        supprimerImageOffreUseCase.executer(
                idOffre, idImage, version, utilisateurCourant.id());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{idOffre}/images/{idImage}")
    @PreAuthorize("hasAuthority('PERM_OFFRE_CONSULTER')")
    public ResponseEntity<byte[]> telechargerImage(@PathVariable String idOffre,
                                                   @PathVariable String idImage) {
        chargerVisible(idOffre);
        OffreImage image = offreRepository.trouverImageParId(idImage)
                .filter(candidate -> idOffre.equals(candidate.getIdOffre()))
                .orElseThrow(() -> new ImageOffreIntrouvableException(idImage));
        return ResponseEntity.ok()
                .contentType(typeMedia(image.getChemin()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + idImage + "\"")
                .body(stockageImage.lire(image.getChemin()));
    }

    // ==================== VisibilitÃ© RG-14 ====================

    private OffresStages chargerVisible(String idOffre) {
        OffresStages offre = offreRepository.trouverParId(idOffre)
                .orElseThrow(() -> new OffreIntrouvableException(idOffre));
        offre = serviceClotureOffres.cloturerSiEcheance(offre);
        if (!estVisible(offre)) {
            throw new AccessDeniedException("Cette offre n'est pas accessible.");
        }
        return offre;
    }

    private boolean estVisible(OffresStages offre) {
        if (utilisateurCourant.voitTout()) {
            return true;
        }
        return switch (offre.getStatutOffre()) {
            case PUBLIEE, SUSPENDUE -> true;
            case BROUILLON -> utilisateurCourant.id().equals(offre.getIdCreateur());
            case EN_ATTENTE -> utilisateurCourant.possede("OFFRE_VOIR_EN_ATTENTE");
            case CLOTUREE, RETIREE -> estActeurDuProcessus(offre);
        };
    }

    private boolean estActeurDuProcessus(OffresStages offre) {
        if (utilisateurCourant.id().equals(offre.getIdCreateur())
                || utilisateurCourant.id().equals(offre.getIdDernierModificateur())
                || utilisateurCourant.id().equals(offre.getIdValidateur())) {
            return true;
        }
        Optional<String> entreprise = utilisateurCourant.idEntreprise();
        if (entreprise.isPresent()
                && chaineRecrutement.entrepriseDeLOffre(offre.getIdOffre())
                        .map(entreprise.get()::equals)
                        .orElse(false)) {
            return true;
        }
        return diplomeACandidate(offre);
    }

    private boolean diplomeACandidate(OffresStages offre) {
        Optional<String> idDiplome = utilisateurCourant.idDiplome();
        if (idDiplome.isEmpty()) {
            return false;
        }
        for (Publication publication : publicationRepository.trouverParOffre(offre.getIdOffre())) {
            for (Candidature candidature :
                    candidatureRepository.trouverParPublication(publication.getIdPublication())) {
                if (idDiplome.get().equals(candidature.getIdDiplome())) {
                    return true;
                }
            }
        }
        return false;
    }

    // ==================== Vues ====================

    private static ApiDtos.OffreImageVue vueImage(OffreImage image) {
        return new ApiDtos.OffreImageVue(
                image.getIdImage(),
                "/api/offres/" + image.getIdOffre() + "/images/" + image.getIdImage(),
                image.getOrdre(),
                image.getDateAjout());
    }

    private static ApiDtos.OffreVue vue(OffresStages offre) {
        return new ApiDtos.OffreVue(
                offre.getIdOffre(),
                offre.getIntitule(),
                offre.getDescription(),
                offre.getVilleStage(),
                offre.getDureeMois(),
                offre.getStatutOffre() != null ? offre.getStatutOffre().name() : null,
                offre.getNbrePlaces(),
                offre.getIdPoste(),
                offre.getIdDomaine(),
                offre.getIdConvention(),
                offre.getDateCloture(),
                offre.getVersion(),
                offre.getIdCreateur(),
                offre.getIdDernierModificateur(),
                offre.getIdValidateur(),
                offre.getDateCreation(),
                offre.getDateSoumission(),
                offre.getDateValidation(),
                offre.getDateDerniereModification(),
                offre.isDejaPubliee());
    }

    private static MediaType typeMedia(String chemin) {
        if (chemin == null) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        String nom = chemin.toLowerCase();
        if (nom.endsWith(".png")) return MediaType.IMAGE_PNG;
        if (nom.endsWith(".gif")) return MediaType.IMAGE_GIF;
        if (nom.endsWith(".webp")) return MediaType.parseMediaType("image/webp");
        return MediaType.IMAGE_JPEG;
    }
}




