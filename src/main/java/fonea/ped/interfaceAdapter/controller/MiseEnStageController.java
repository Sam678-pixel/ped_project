package fonea.ped.interfaceAdapter.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.MotifDecrochage;
import fonea.ped.entity.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapter.controller.ApiDtos;
import fonea.ped.usecase.miseEnStage.AnnulerMiseEnStageRequest;
import fonea.ped.usecase.miseEnStage.AnnulerMiseEnStageUseCase;
import fonea.ped.usecase.miseEnStage.DeclarerDecrochageRequest;
import fonea.ped.usecase.miseEnStage.DeclarerDecrochageResponse;
import fonea.ped.usecase.miseEnStage.DeclarerDecrochageUseCase;
import fonea.ped.usecase.miseEnStage.DemarrerStageRequest;
import fonea.ped.usecase.miseEnStage.DemarrerStageResponse;
import fonea.ped.usecase.miseEnStage.DemarrerStageUseCase;
import fonea.ped.usecase.miseEnStage.MettreEnStageRequest;
import fonea.ped.usecase.miseEnStage.MettreEnStageResponse;
import fonea.ped.usecase.miseEnStage.MettreEnStageUseCase;
import fonea.ped.usecase.miseEnStage.RenouvelerStageRequest;
import fonea.ped.usecase.miseEnStage.RenouvelerStageResponse;
import fonea.ped.usecase.miseEnStage.RenouvelerStageUseCase;
import fonea.ped.usecase.miseEnStage.TerminerStageRequest;
import fonea.ped.usecase.miseEnStage.TerminerStageResponse;
import fonea.ped.usecase.miseEnStage.TerminerStageUseCase;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.miseEnStage.MotifDecrochageRepository;
import fonea.ped.usecase.ChaineRecrutement;

/**
 * API de gestion des stages : dÃ©cision de mise en stage par FONEA (RG-43),
 * dÃ©marrage, clÃ´ture, dÃ©claration de dÃ©crochage par l'entreprise, renouvellement,
 * annulation par FONEA et consultation.
 *
 * <p>Chaque opÃ©ration vÃ©rifie que l'entreprise connectÃ©e est bien propriÃ©taire
 * du stage concernÃ© (TBAC) ou que le diplÃ´mÃ© consulte son propre stage ; un
 * administrateur ou un agent FONEA voit tout.</p>
 */
@RestController
@RequestMapping("/api/mises-en-stage")
public class MiseEnStageController {

    private final MettreEnStageUseCase mettreEnStageUseCase;
    private final DemarrerStageUseCase demarrerStageUseCase;
    private final TerminerStageUseCase terminerStageUseCase;
    private final DeclarerDecrochageUseCase declarerDecrochageUseCase;
    private final RenouvelerStageUseCase renouvelerStageUseCase;
    private final AnnulerMiseEnStageUseCase annulerMiseEnStageUseCase;
    private final MiseEnStageRepository miseEnStageRepository;
    private final MotifDecrochageRepository motifDecrochageRepository;
    private final ChaineRecrutement chaineRecrutement;
    private final UtilisateurCourant utilisateurCourant;

    public MiseEnStageController(MettreEnStageUseCase mettreEnStageUseCase,
                                 DemarrerStageUseCase demarrerStageUseCase,
                                 TerminerStageUseCase terminerStageUseCase,
                                 DeclarerDecrochageUseCase declarerDecrochageUseCase,
                                 RenouvelerStageUseCase renouvelerStageUseCase,
                                 AnnulerMiseEnStageUseCase annulerMiseEnStageUseCase,
                                 MiseEnStageRepository miseEnStageRepository,
                                 MotifDecrochageRepository motifDecrochageRepository,
                                 ChaineRecrutement chaineRecrutement,
                                 UtilisateurCourant utilisateurCourant) {
        this.mettreEnStageUseCase = mettreEnStageUseCase;
        this.demarrerStageUseCase = demarrerStageUseCase;
        this.terminerStageUseCase = terminerStageUseCase;
        this.declarerDecrochageUseCase = declarerDecrochageUseCase;
        this.renouvelerStageUseCase = renouvelerStageUseCase;
        this.annulerMiseEnStageUseCase = annulerMiseEnStageUseCase;
        this.miseEnStageRepository = miseEnStageRepository;
        this.motifDecrochageRepository = motifDecrochageRepository;
        this.chaineRecrutement = chaineRecrutement;
        this.utilisateurCourant = utilisateurCourant;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_CONSULTER')")
    public List<ApiDtos.MiseEnStageVue> lister() {
        List<MiseEnStage> stages;
        if (utilisateurCourant.voitTout()) {
            stages = miseEnStageRepository.trouverToutes();
        } else if (utilisateurCourant.aRole("ENTREPRISE")) {
            stages = miseEnStageRepository.trouverParEntreprise(
                    utilisateurCourant.idEntrepriseObligatoire());
        } else {
            stages = miseEnStageRepository.trouverParDiplome(
                    utilisateurCourant.idDiplomeObligatoire());
        }
        return stages.stream().map(MiseEnStageController::vue).toList();
    }

    @GetMapping("/{idMiseStage}")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_CONSULTER')")
    public ApiDtos.MiseEnStageVue consulter(@PathVariable String idMiseStage) {
        MiseEnStage miseEnStage = miseEnStageRepository.trouverParId(idMiseStage)
                .orElseThrow(() -> new MiseEnStageIntrouvableException(idMiseStage));
        if (!utilisateurCourant.voitTout()) {
            if (utilisateurCourant.aRole("ENTREPRISE")) {
                utilisateurCourant.exigerEntreprise(miseEnStage.getIdEntreprise());
            } else {
                utilisateurCourant.exigerDiplome(diplomeProprietaire(idMiseStage));
            }
        }
        return vue(miseEnStage);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_FAIRE')")
    public MettreEnStageResponse mettreEnStage(@RequestBody ApiDtos.MettreEnStage corps) {
        MettreEnStageRequest requete = new MettreEnStageRequest(
                corps.idSelection(),
                corps.dateDebut(),
                corps.dateFinStage());
        return mettreEnStageUseCase.executer(requete);
    }

    /**
     * DÃ©marrage du stage par l'entreprise propriÃ©taire.
     *
     * <p>La matrice ne prÃ©voit pas de permission Â« dÃ©marrer Â» : l'opÃ©ration
     * relÃ¨ve du cycle de vie entreprise et reste donc rÃ©servÃ©e Ã 
     * {@code MISE_EN_STAGE_TERMINER}, qui borne dÃ©jÃ  l'entreprise Ã  ses
     * propres stages (RG-42).</p>
     */
    @PostMapping("/{idMiseStage}/demarrer")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_TERMINER')")
    public DemarrerStageResponse demarrer(@PathVariable String idMiseStage) {
        utilisateurCourant.exigerEntreprise(entrepriseProprietaire(idMiseStage));
        return demarrerStageUseCase.executer(new DemarrerStageRequest(idMiseStage));
    }

    @PostMapping("/{idMiseStage}/terminer")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_TERMINER')")
    public TerminerStageResponse terminer(@PathVariable String idMiseStage) {
        utilisateurCourant.exigerEntreprise(entrepriseProprietaire(idMiseStage));
        return terminerStageUseCase.executer(new TerminerStageRequest(idMiseStage));
    }

    @PostMapping("/{idMiseStage}/decrochage")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_DECROCHAGE')")
    public DeclarerDecrochageResponse declarerDecrochage(
            @PathVariable String idMiseStage,
            @RequestBody ApiDtos.DeclarerDecrochage corps) {

        String entrepriseProprietaire = entrepriseProprietaire(idMiseStage);
        utilisateurCourant.exigerEntreprise(entrepriseProprietaire);

        MotifDecrochage motif = motifDecrochageRepository
                .trouverParId(corps.idMotifDecrochage())
                .orElseThrow(() -> new ReferenceIntrouvableException(
                        "Motif de dÃ©crochage", corps.idMotifDecrochage()));

        DeclarerDecrochageRequest requete = new DeclarerDecrochageRequest(
                idMiseStage, motif, entrepriseProprietaire, utilisateurCourant.id());
        return declarerDecrochageUseCase.executer(requete);
    }

    @PostMapping("/{idMiseStage}/renouvellement")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_RENOUVELER')")
    public RenouvelerStageResponse renouveler(
            @PathVariable String idMiseStage,
            @RequestBody ApiDtos.RenouvelerStage corps) {

        String entrepriseProprietaire = entrepriseProprietaire(idMiseStage);
        utilisateurCourant.exigerEntreprise(entrepriseProprietaire);

        RenouvelerStageRequest requete = new RenouvelerStageRequest(
                idMiseStage, corps.nouvelleDateDebut(), corps.nouvelleDateFin());
        return renouvelerStageUseCase.executer(requete);
    }

    @PostMapping("/{idMiseStage}/annuler")
    @PreAuthorize("hasAuthority('PERM_MISE_EN_STAGE_ANNULER')")
    public ApiDtos.MiseEnStageVue annuler(
            @PathVariable String idMiseStage,
            @RequestBody ApiDtos.AnnulerMiseEnStage corps) {
        MiseEnStage miseEnStage = annulerMiseEnStageUseCase.executer(
                new AnnulerMiseEnStageRequest(
                        idMiseStage, utilisateurCourant.id(), corps.motif()));
        return vue(miseEnStage);
    }

    private String entrepriseProprietaire(String idMiseStage) {
        return chaineRecrutement.entrepriseDeLaMiseEnStage(idMiseStage)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de dÃ©terminer l'entreprise de la mise en stage "
                                + idMiseStage + "."));
    }

    private String diplomeProprietaire(String idMiseStage) {
        return chaineRecrutement.diplomeDeLaMiseEnStage(idMiseStage)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de dÃ©terminer le diplÃ´mÃ© de la mise en stage "
                                + idMiseStage + "."));
    }

    private static ApiDtos.MiseEnStageVue vue(MiseEnStage miseEnStage) {
        return new ApiDtos.MiseEnStageVue(
                miseEnStage.getIdMiseStage(),
                miseEnStage.getDateDebut(),
                miseEnStage.getDateFin(),
                miseEnStage.getStatutStage() != null
                        ? miseEnStage.getStatutStage().name() : null,
                miseEnStage.getIdSelection(),
                miseEnStage.getIdEntreprise(),
                miseEnStage.getIdAuteurAnnulation(),
                miseEnStage.getDateAnnulation(),
                miseEnStage.getMotifAnnulation());
    }
}




