package fonea.ped.interfaceAdapters.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.domain.MiseEnStage.MiseEnStage;
import fonea.ped.domain.MiseEnStage.MotifDecrochage;
import fonea.ped.domain.exceptions.MiseEnStageIntrouvableException;
import fonea.ped.domain.exceptions.ReferenceIntrouvableException;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapters.controllers.dto.ApiDtos;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.annulerMiseEnStage.AnnulerMiseEnStageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.annulerMiseEnStage.AnnulerMiseEnStageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.declarerDecrochage.DeclarerDecrochageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.declarerDecrochage.DeclarerDecrochageResponse;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.declarerDecrochage.DeclarerDecrochageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.demarrerStage.DemarrerStageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.demarrerStage.DemarrerStageResponse;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.demarrerStage.DemarrerStageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.mettreEnStage.MettreEnStageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.mettreEnStage.MettreEnStageResponse;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.mettreEnStage.MettreEnStageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.renouvelerstage.RenouvelerStageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.renouvelerstage.RenouvelerStageResponse;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.renouvelerstage.RenouvelerStageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.terminerStage.TerminerStageRequest;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.terminerStage.TerminerStageResponse;
import fonea.ped.useCase.useCaseMiseEnStage.UseCase.terminerStage.TerminerStageUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MiseEnStageRepository;
import fonea.ped.useCase.useCaseMiseEnStage.ports.MotifDecrochageRepository;
import fonea.ped.useCase.useCaseMiseEnStage.service.ChaineRecrutement;

/**
 * API de gestion des stages : décision de mise en stage par FONEA (RG-43),
 * démarrage, clôture, déclaration de décrochage par l'entreprise, renouvellement,
 * annulation par FONEA et consultation.
 *
 * <p>Chaque opération vérifie que l'entreprise connectée est bien propriétaire
 * du stage concerné (TBAC) ou que le diplômé consulte son propre stage ; un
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
     * Démarrage du stage par l'entreprise propriétaire.
     *
     * <p>La matrice ne prévoit pas de permission « démarrer » : l'opération
     * relève du cycle de vie entreprise et reste donc réservée à
     * {@code MISE_EN_STAGE_TERMINER}, qui borne déjà l'entreprise à ses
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
                        "Motif de décrochage", corps.idMotifDecrochage()));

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
                        "Impossible de déterminer l'entreprise de la mise en stage "
                                + idMiseStage + "."));
    }

    private String diplomeProprietaire(String idMiseStage) {
        return chaineRecrutement.diplomeDeLaMiseEnStage(idMiseStage)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer le diplômé de la mise en stage "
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
