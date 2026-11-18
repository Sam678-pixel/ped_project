package fonea.ped.interfaceAdapters.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.domain.exceptions.ContratIntrouvableException;
import fonea.ped.domain.insertion.Contrat;
import fonea.ped.domain.insertion.Insertion;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapters.controllers.dto.ApiDtos;
import fonea.ped.useCase.useCaseInsertion.ports.ContratRepository;
import fonea.ped.useCase.useCaseInsertion.ports.InsertionRepository;
import fonea.ped.useCase.useCaseInsertion.service.ChaineInsertion;
import fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat.AccepterContratRequest;
import fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat.AccepterContratResponse;
import fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat.AccepterContratUseCase;
import fonea.ped.useCase.useCaseInsertion.useCase.inserer.InsererRequest;
import fonea.ped.useCase.useCaseInsertion.useCase.inserer.InsererResponse;
import fonea.ped.useCase.useCaseInsertion.useCase.inserer.InsererUseCase;
import fonea.ped.useCase.useCaseInsertion.useCase.refuserContrat.RefuserContratRequest;
import fonea.ped.useCase.useCaseInsertion.useCase.refuserContrat.RefuserContratResponse;
import fonea.ped.useCase.useCaseInsertion.useCase.refuserContrat.RefuserContratUseCase;

/**
 * API d'insertion professionnelle : l'entreprise propose un contrat de travail
 * au diplômé à la fin du stage (RG-50), le diplômé l'accepte ou le refuse
 * (RG-52), et chacun consulte ses propres insertions et contrats (RG-55).
 */
@RestController
@RequestMapping("/api/insertions")
public class InsertionController {

    private final InsererUseCase insererUseCase;
    private final AccepterContratUseCase accepterContratUseCase;
    private final RefuserContratUseCase refuserContratUseCase;
    private final InsertionRepository insertionRepository;
    private final ContratRepository contratRepository;
    private final ChaineInsertion chaineInsertion;
    private final UtilisateurCourant utilisateurCourant;

    public InsertionController(InsererUseCase insererUseCase,
                               AccepterContratUseCase accepterContratUseCase,
                               RefuserContratUseCase refuserContratUseCase,
                               InsertionRepository insertionRepository,
                               ContratRepository contratRepository,
                               ChaineInsertion chaineInsertion,
                               UtilisateurCourant utilisateurCourant) {
        this.insererUseCase = insererUseCase;
        this.accepterContratUseCase = accepterContratUseCase;
        this.refuserContratUseCase = refuserContratUseCase;
        this.insertionRepository = insertionRepository;
        this.contratRepository = contratRepository;
        this.chaineInsertion = chaineInsertion;
        this.utilisateurCourant = utilisateurCourant;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_CONTRAT_CREER')")
    public InsererResponse inserer(@RequestBody ApiDtos.Inserer corps) {
        // Seule l'entreprise qui emploie le stagiaire peut l'embaucher.
        String entrepriseProprietaire = chaineInsertion
                .entrepriseDeLaMiseEnStage(corps.idMiseStage())
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de la mise en stage "
                                + corps.idMiseStage() + "."));
        utilisateurCourant.exigerEntreprise(entrepriseProprietaire);

        InsererRequest requete = new InsererRequest(
                corps.idMiseStage(),
                corps.idPoste(),
                corps.idTypeContrat(),
                corps.dateEmbauche(),
                corps.dateDebutContrat(),
                corps.dateFinContrat(),
                corps.salaire());

        return insererUseCase.executer(requete);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CONTRAT_CONSULTER')")
    public List<ApiDtos.InsertionVue> listerInsertions() {
        return insertionsVisibles().stream().map(InsertionController::vue).toList();
    }

    @GetMapping("/contrats")
    @PreAuthorize("hasAuthority('PERM_CONTRAT_CONSULTER')")
    public List<ApiDtos.ContratVue> listerContrats() {
        return contratsVisibles().stream().map(InsertionController::vue).toList();
    }

    @GetMapping("/contrats/{idContrat}")
    @PreAuthorize("hasAuthority('PERM_CONTRAT_CONSULTER')")
    public ApiDtos.ContratVue consulterContrat(@PathVariable String idContrat) {
        Contrat contrat = contratRepository.trouverParId(idContrat)
                .orElseThrow(() -> new ContratIntrouvableException(idContrat));
        verifierAccesContrat(idContrat);
        return vue(contrat);
    }

    @PostMapping("/contrats/{idContrat}/accepter")
    @PreAuthorize("hasAuthority('PERM_CONTRAT_ACCEPTER')")
    public AccepterContratResponse accepter(@PathVariable String idContrat) {
        exigerDiplomeProprietaire(idContrat);
        return accepterContratUseCase.executer(
                new AccepterContratRequest(idContrat));
    }

    @PostMapping("/contrats/{idContrat}/refuser")
    @PreAuthorize("hasAuthority('PERM_CONTRAT_ACCEPTER')")
    public RefuserContratResponse refuser(@PathVariable String idContrat,
                                          @RequestBody ApiDtos.RefuserContrat corps) {
        exigerDiplomeProprietaire(idContrat);
        return refuserContratUseCase.executer(
                new RefuserContratRequest(idContrat, corps.motif()));
    }

    private void exigerDiplomeProprietaire(String idContrat) {
        utilisateurCourant.exigerDiplome(
                chaineInsertion.diplomeDuContrat(idContrat)
                        .orElseThrow(() -> new ContratIntrouvableException(idContrat)));
    }

    private void verifierAccesContrat(String idContrat) {
        if (utilisateurCourant.voitTout()) {
            return;
        }
        if (utilisateurCourant.aRole("ENTREPRISE")) {
            utilisateurCourant.exigerEntreprise(
                    chaineInsertion.entrepriseDuContrat(idContrat)
                            .orElseThrow(() -> new ContratIntrouvableException(idContrat)));
        } else {
            utilisateurCourant.exigerDiplome(
                    chaineInsertion.diplomeDuContrat(idContrat)
                            .orElseThrow(() -> new ContratIntrouvableException(idContrat)));
        }
    }

    private List<Insertion> insertionsVisibles() {
        List<Insertion> insertions = insertionRepository.trouverToutes();
        if (utilisateurCourant.voitTout()) {
            return insertions;
        }
        if (utilisateurCourant.aRole("ENTREPRISE")) {
            String idEntreprise = utilisateurCourant.idEntrepriseObligatoire();
            return insertions.stream()
                    .filter(insertion -> chaineInsertion
                            .entrepriseDeLInsertion(insertion.getIdInsertion())
                            .map(idEntreprise::equals)
                            .orElse(false))
                    .toList();
        }
        String idDiplome = utilisateurCourant.idDiplomeObligatoire();
        return insertions.stream()
                .filter(insertion -> chaineInsertion
                        .diplomeDeLInsertion(insertion.getIdInsertion())
                        .map(idDiplome::equals)
                        .orElse(false))
                .toList();
    }

    private List<Contrat> contratsVisibles() {
        List<Contrat> contrats = contratRepository.trouverTous();
        if (utilisateurCourant.voitTout()) {
            return contrats;
        }
        if (utilisateurCourant.aRole("ENTREPRISE")) {
            String idEntreprise = utilisateurCourant.idEntrepriseObligatoire();
            return contrats.stream()
                    .filter(contrat -> chaineInsertion
                            .entrepriseDuContrat(contrat.getIdContrat())
                            .map(idEntreprise::equals)
                            .orElse(false))
                    .toList();
        }
        String idDiplome = utilisateurCourant.idDiplomeObligatoire();
        return contrats.stream()
                .filter(contrat -> chaineInsertion
                        .diplomeDuContrat(contrat.getIdContrat())
                        .map(idDiplome::equals)
                        .orElse(false))
                .toList();
    }

    private static ApiDtos.InsertionVue vue(Insertion insertion) {
        return new ApiDtos.InsertionVue(
                insertion.getIdInsertion(),
                insertion.getDateEmbauche(),
                insertion.getIdPoste(),
                insertion.getIdMiseStage());
    }

    private static ApiDtos.ContratVue vue(Contrat contrat) {
        return new ApiDtos.ContratVue(
                contrat.getIdContrat(),
                contrat.getIdInsertion(),
                contrat.getDateDebut(),
                contrat.getDateFin(),
                contrat.getSalaire(),
                contrat.getIdTypeContrat(),
                contrat.getStatut() != null ? contrat.getStatut().name() : null,
                contrat.getDateReponse(),
                contrat.getMotifRefus());
    }
}
