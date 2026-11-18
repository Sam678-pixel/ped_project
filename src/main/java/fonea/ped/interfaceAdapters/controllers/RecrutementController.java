package fonea.ped.interfaceAdapters.controllers;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.exceptions.EntretienIntrouvableException;
import fonea.ped.domain.exceptions.PreselectionIntrouvableException;
import fonea.ped.domain.exceptions.PreselectionNonValideeException;
import fonea.ped.domain.exceptions.SelectionIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.domain.recrutement.Document;
import fonea.ped.domain.recrutement.Entretien;
import fonea.ped.domain.recrutement.LotPreselection;
import fonea.ped.domain.recrutement.Preselection;
import fonea.ped.domain.recrutement.Selection;
import fonea.ped.infrastructure.securite.AgentFoneaCourant;
import fonea.ped.infrastructure.securite.PorteePreselection;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapters.controllers.dto.ApiDtos;
import fonea.ped.useCase.useCaseDiplome.useCase.postuler.PostulerRequest;
import fonea.ped.useCase.useCaseDiplome.useCase.postuler.PostulerResponse;
import fonea.ped.useCase.useCaseDiplome.useCase.postuler.PostulerUseCase;
import fonea.ped.useCase.useCaseMiseEnStage.service.ChaineRecrutement;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.EntretienRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.LotPreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.PreselectionRepository;
import fonea.ped.useCase.useCaseRecrutement.ports.SelectionRepository;
import fonea.ped.useCase.useCaseRecrutement.useCase.PreselectionnerRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.PreselectionnerResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.PreselectionnerUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.proposerRepartition.PropositionRepartitionResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.proposerRepartition.ProposerRepartitionPreselectionUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.rejeterCandidature.RejeterCandidatureRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.rejeterCandidature.RejeterCandidatureUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.AffectationPreselection;
import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.RepartirPreselectionRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.RepartirPreselectionResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection.RepartirPreselectionUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.retirerCandidature.RetirerCandidatureRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.retirerCandidature.RetirerCandidatureUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.selectionner.SelectionnerRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.selectionner.SelectionnerResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.selectionner.SelectionnerUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.annulerEntretien.AnnulerEntretienRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.annulerEntretien.AnnulerEntretienUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.annulerSelection.AnnulerSelectionRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.annulerSelection.AnnulerSelectionUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.entretien.EntretienResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.planifierEntretien.PlanifierEntretienRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.planifierEntretien.PlanifierEntretienUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.reporterEntretien.ReporterEntretienRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.reporterEntretien.ReporterEntretienUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionResponse;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerSelection.ValiderSelectionUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.televerserDocument.TeleverserDocumentRequest;
import fonea.ped.useCase.useCaseRecrutement.useCase.televerserDocument.TeleverserDocumentUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerLot.ValiderLotPreselectionUseCase;
import fonea.ped.useCase.useCaseRecrutement.useCase.validerOffre.ValiderPreselectionOffreUseCase;

/**
 * API du recrutement : postuler (diplômé), présélectionner et sélectionner
 * (FONEA), et consultation filtrée des candidatures, présélections et
 * sélections.
 */
@RestController
@RequestMapping("/api")
public class RecrutementController {

    private final PostulerUseCase postulerUseCase;
    private final PreselectionnerUseCase preselectionnerUseCase;
    private final SelectionnerUseCase selectionnerUseCase;
    private final PlanifierEntretienUseCase planifierEntretienUseCase;
    private final ReporterEntretienUseCase reporterEntretienUseCase;
    private final AnnulerEntretienUseCase annulerEntretienUseCase;
    private final ValiderSelectionUseCase validerSelectionUseCase;
    private final AnnulerSelectionUseCase annulerSelectionUseCase;
    private final TeleverserDocumentUseCase televerserDocumentUseCase;
    private final RetirerCandidatureUseCase retirerCandidatureUseCase;
    private final RejeterCandidatureUseCase rejeterCandidatureUseCase;
    private final ProposerRepartitionPreselectionUseCase proposerRepartitionUseCase;
    private final RepartirPreselectionUseCase repartirPreselectionUseCase;
    private final ValiderLotPreselectionUseCase validerLotPreselectionUseCase;
    private final ValiderPreselectionOffreUseCase validerPreselectionOffreUseCase;
    private final CandidatureRepository candidatureRepository;
    private final PreselectionRepository preselectionRepository;
    private final LotPreselectionRepository lotPreselectionRepository;
    private final SelectionRepository selectionRepository;
    private final EntretienRepository entretienRepository;
    private final ChaineRecrutement chaineRecrutement;
    private final UtilisateurCourant utilisateurCourant;
    private final AgentFoneaCourant agentFoneaCourant;
    private final PorteePreselection porteePreselection;

    public RecrutementController(PostulerUseCase postulerUseCase,
                                 PreselectionnerUseCase preselectionnerUseCase,
                                 SelectionnerUseCase selectionnerUseCase,
                                 PlanifierEntretienUseCase planifierEntretienUseCase,
                                 ReporterEntretienUseCase reporterEntretienUseCase,
                                 AnnulerEntretienUseCase annulerEntretienUseCase,
                                 ValiderSelectionUseCase validerSelectionUseCase,
                                 AnnulerSelectionUseCase annulerSelectionUseCase,
                                 TeleverserDocumentUseCase televerserDocumentUseCase,
                                 RetirerCandidatureUseCase retirerCandidatureUseCase,
                                 RejeterCandidatureUseCase rejeterCandidatureUseCase,
                                 ProposerRepartitionPreselectionUseCase proposerRepartitionUseCase,
                                 RepartirPreselectionUseCase repartirPreselectionUseCase,
                                 ValiderLotPreselectionUseCase validerLotPreselectionUseCase,
                                 ValiderPreselectionOffreUseCase validerPreselectionOffreUseCase,
                                 CandidatureRepository candidatureRepository,
                                 PreselectionRepository preselectionRepository,
                                 LotPreselectionRepository lotPreselectionRepository,
                                 SelectionRepository selectionRepository,
                                 EntretienRepository entretienRepository,
                                 ChaineRecrutement chaineRecrutement,
                                 UtilisateurCourant utilisateurCourant,
                                 AgentFoneaCourant agentFoneaCourant,
                                 PorteePreselection porteePreselection) {
        this.postulerUseCase = postulerUseCase;
        this.preselectionnerUseCase = preselectionnerUseCase;
        this.selectionnerUseCase = selectionnerUseCase;
        this.planifierEntretienUseCase = planifierEntretienUseCase;
        this.reporterEntretienUseCase = reporterEntretienUseCase;
        this.annulerEntretienUseCase = annulerEntretienUseCase;
        this.validerSelectionUseCase = validerSelectionUseCase;
        this.annulerSelectionUseCase = annulerSelectionUseCase;
        this.televerserDocumentUseCase = televerserDocumentUseCase;
        this.retirerCandidatureUseCase = retirerCandidatureUseCase;
        this.rejeterCandidatureUseCase = rejeterCandidatureUseCase;
        this.proposerRepartitionUseCase = proposerRepartitionUseCase;
        this.repartirPreselectionUseCase = repartirPreselectionUseCase;
        this.validerLotPreselectionUseCase = validerLotPreselectionUseCase;
        this.validerPreselectionOffreUseCase = validerPreselectionOffreUseCase;
        this.candidatureRepository = candidatureRepository;
        this.preselectionRepository = preselectionRepository;
        this.lotPreselectionRepository = lotPreselectionRepository;
        this.selectionRepository = selectionRepository;
        this.entretienRepository = entretienRepository;
        this.chaineRecrutement = chaineRecrutement;
        this.utilisateurCourant = utilisateurCourant;
        this.agentFoneaCourant = agentFoneaCourant;
        this.porteePreselection = porteePreselection;
    }

    // ==================== Candidatures ====================

    @GetMapping("/candidatures")
    @PreAuthorize("hasAnyAuthority('PERM_CANDIDATURE_SUIVRE','PERM_CANDIDATURE_CONSULTER_DOSSIER')")
    public List<ApiDtos.CandidatureVue> listerCandidatures() {
        List<Candidature> candidatures;
        if (utilisateurCourant.voitTout()) {
            candidatures = candidatureRepository.trouverToutes();
        } else if (utilisateurCourant.aRole("ENTREPRISE")) {
            String idEntreprise = utilisateurCourant.idEntrepriseObligatoire();
            candidatures = candidatureRepository.trouverToutes().stream()
                    .filter(candidature -> chaineRecrutement
                            .entrepriseDeLaCandidature(candidature.getIdCandidature())
                            .map(idEntreprise::equals)
                            .orElse(false))
                    .toList();
        } else {
            candidatures = candidatureRepository.candidaturesParDiplome(
                    utilisateurCourant.idDiplomeObligatoire());
        }
        if (porteePreselection.estAgentDePreselection()) {
            Set<String> autorisees = porteePreselection.idCandidaturesAutorisees();
            candidatures = candidatures.stream()
                    .filter(candidature -> autorisees.contains(
                            candidature.getIdCandidature()))
                    .toList();
        }
        return candidatures.stream().map(RecrutementController::vue).toList();
    }

    @GetMapping("/candidatures/{idCandidature}")
    @PreAuthorize("hasAnyAuthority('PERM_CANDIDATURE_SUIVRE','PERM_CANDIDATURE_CONSULTER_DOSSIER')")
    public ApiDtos.CandidatureVue consulterCandidature(@PathVariable String idCandidature) {
        Candidature candidature = candidatureRepository.trouverParId(idCandidature)
                .orElseThrow(() -> new CandidatureIntrouvableException(idCandidature));

        // RG-31/RG-55 : un agent de présélection n'accède qu'aux dossiers de son lot.
        if (porteePreselection.estAgentDePreselection()
                && !porteePreselection.idCandidaturesAutorisees().contains(idCandidature)) {
            throw new AccessDeniedException(
                    "Cette candidature n'appartient pas à l'un de vos lots.");
        }

        if (!utilisateurCourant.voitTout()) {
            if (utilisateurCourant.aRole("ENTREPRISE")) {
                utilisateurCourant.exigerEntreprise(
                        entrepriseProprietaireCandidature(idCandidature));
            } else {
                utilisateurCourant.exigerDiplome(candidature.getIdDiplome());
            }
        }
        return vue(candidature);
    }

    // ==================== Présélections ====================

    @GetMapping("/preselections")
    @PreAuthorize("hasAnyAuthority('PERM_PRESELECTION_FAIRE','PERM_CANDIDATURE_CONSULTER_DOSSIER')")
    public List<ApiDtos.PreselectionVue> listerPreselections() {
        List<Preselection> preselections;
        if (utilisateurCourant.voitTout()) {
            preselections = preselectionRepository.trouverToutes();
        } else {
            String idEntreprise = utilisateurCourant.idEntrepriseObligatoire();
            // RG-35 : l'entreprise ne voit la liste qu'une fois la présélection validée.
            preselections = preselectionRepository.trouverToutes().stream()
                    .filter(Preselection::estValidee)
                    .filter(preselection -> chaineRecrutement
                            .entrepriseDeLaPreselection(preselection.getIdPreselection())
                            .map(idEntreprise::equals)
                            .orElse(false))
                    .toList();
        }
        if (porteePreselection.estAgentDePreselection()) {
            Set<String> lots = porteePreselection.idLotsAutorises();
            preselections = preselections.stream()
                    .filter(preselection -> preselection.getIdLot() != null
                            && lots.contains(preselection.getIdLot()))
                    .toList();
        }
        return preselections.stream().map(RecrutementController::vue).toList();
    }

    @GetMapping("/preselections/{idPreselection}")
    @PreAuthorize("hasAnyAuthority('PERM_PRESELECTION_FAIRE','PERM_CANDIDATURE_CONSULTER_DOSSIER')")
    public ApiDtos.PreselectionVue consulterPreselection(
            @PathVariable String idPreselection) {
        Preselection preselection = preselectionRepository.trouverParId(idPreselection)
                .orElseThrow(() -> new PreselectionIntrouvableException(idPreselection));

        // RG-31/RG-55 : un agent de présélection n'accède qu'aux lots qui lui sont affectés.
        if (porteePreselection.estAgentDePreselection()
                && (preselection.getIdLot() == null
                        || !porteePreselection.idLotsAutorises()
                                .contains(preselection.getIdLot()))) {
            throw new AccessDeniedException(
                    "Cette présélection n'appartient pas à l'un de vos lots.");
        }

        if (!utilisateurCourant.voitTout()) {
            if (!utilisateurCourant.aRole("ENTREPRISE")) {
                throw new AccessDeniedException(
                        "Vous ne pouvez pas consulter cette présélection.");
            }
            utilisateurCourant.exigerEntreprise(
                    chaineRecrutement.entrepriseDeLaPreselection(idPreselection)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Impossible de déterminer l'entreprise de la présélection "
                                            + idPreselection + ".")));
            if (!preselection.estValidee()) {
                throw PreselectionNonValideeException.pourPreselection(idPreselection);
            }
        }
        return vue(preselection);
    }

    /** Liste des présélectionnés d'une offre (RG-35 : validée pour l'entreprise). */
    @GetMapping("/offres/{idOffre}/preselections")
    @PreAuthorize("hasAnyAuthority('PERM_PRESELECTION_FAIRE','PERM_CANDIDATURE_CONSULTER_DOSSIER')")
    public List<ApiDtos.PreselectionVue> listerPreselectionsDeLOffre(
            @PathVariable String idOffre) {
        utilisateurCourant.exigerEntreprise(entrepriseProprietaireOffre(idOffre));

        return preselectionRepository.trouverParOffre(idOffre).stream()
                .filter(preselection -> utilisateurCourant.voitTout()
                        || preselection.estValidee())
                .filter(preselection -> !porteePreselection.estAgentDePreselection()
                        || (preselection.getIdLot() != null
                                && porteePreselection.idLotsAutorises()
                                        .contains(preselection.getIdLot())))
                .map(RecrutementController::vue)
                .toList();
    }

    /** Proposition de répartition équitable, non enregistrée (RG-32). */
    @GetMapping("/offres/{idOffre}/preselection/proposition")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_REPARTIR')")
    public ApiDtos.PropositionRepartitionVue proposerRepartition(
            @PathVariable String idOffre) {
        PropositionRepartitionResponse proposition =
                proposerRepartitionUseCase.executer(idOffre);
        return new ApiDtos.PropositionRepartitionVue(
                proposition.getIdOffre(),
                proposition.getAffectations().stream()
                        .map(RecrutementController::vue)
                        .toList(),
                proposition.getSuggestionAssistant());
    }

    /** Enregistrement de la répartition ajustée par le responsable (RG-31). */
    @PostMapping("/offres/{idOffre}/preselection/repartition")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_REPARTIR')")
    public List<ApiDtos.LotPreselectionVue> repartirPreselection(
            @PathVariable String idOffre,
            @RequestBody ApiDtos.RepartitionPreselection corps) {
        List<AffectationPreselection> affectations = corps.affectations() == null
                ? List.of()
                : corps.affectations().stream()
                        .map(affectation -> new AffectationPreselection(
                                affectation.idAgent(), affectation.idCandidatures()))
                        .toList();

        RepartirPreselectionResponse resultat = repartirPreselectionUseCase.executer(
                new RepartirPreselectionRequest(idOffre, affectations));
        return resultat.getLots().stream().map(RecrutementController::vue).toList();
    }

    /** Lots d'une offre : tous pour le responsable, les siens pour un agent (RG-33). */
    @GetMapping("/offres/{idOffre}/preselection/lots")
    @PreAuthorize("hasAnyAuthority('PERM_PRESELECTION_REPARTIR','PERM_PRESELECTION_FAIRE')")
    public List<ApiDtos.LotPreselectionVue> listerLotsDeLOffre(
            @PathVariable String idOffre) {
        utilisateurCourant.exigerEntreprise(entrepriseProprietaireOffre(idOffre));

        List<LotPreselection> lots = lotPreselectionRepository.trouverParOffre(idOffre);
        if (!utilisateurCourant.possede("PRESELECTION_REPARTIR")) {
            String idAgent = agentFoneaCourant.idObligatoire();
            lots = lots.stream()
                    .filter(lot -> idAgent.equals(lot.getIdAgent()))
                    .toList();
        }
        return lots.stream().map(RecrutementController::vue).toList();
    }

    /** Lots affectés à l'agent connecté (RG-33). */
    @GetMapping("/preselections/lots/mes-lots")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_FAIRE')")
    public List<ApiDtos.LotPreselectionVue> mesLots() {
        return lotPreselectionRepository
                .trouverParAgent(agentFoneaCourant.idObligatoire()).stream()
                .map(RecrutementController::vue)
                .toList();
    }

    /** Validation du lot par son agent (RG-33). */
    @PostMapping("/preselections/lots/{idLot}/valider")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_FAIRE')")
    public ApiDtos.LotPreselectionVue validerLot(@PathVariable String idLot) {
        LotPreselection lot = validerLotPreselectionUseCase.executer(
                idLot, agentFoneaCourant.idObligatoire());
        return vue(lot);
    }

    /** Validation de tous les lots et de la présélection de l'offre (RG-34). */
    @PostMapping("/offres/{idOffre}/preselection/valider")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_VALIDER')")
    public ApiDtos.PreselectionOffreVue validerPreselectionOffre(
            @PathVariable String idOffre) {
        List<Preselection> preselections =
                validerPreselectionOffreUseCase.executer(idOffre);
        List<LotPreselection> lots = lotPreselectionRepository.trouverParOffre(idOffre);

        return new ApiDtos.PreselectionOffreVue(
                idOffre,
                !lots.isEmpty()
                        && lots.stream().allMatch(LotPreselection::estValide),
                lots.size(),
                (int) lots.stream().filter(LotPreselection::estValide).count(),
                preselections.stream().map(RecrutementController::vue).toList());
    }

    // ==================== Sélections ====================

    @GetMapping("/selections")
    @PreAuthorize("hasAnyAuthority('PERM_SELECTION_FAIRE','PERM_SELECTION_CONSULTER')")
    public List<ApiDtos.SelectionVue> listerSelections() {
        List<Selection> selections;
        if (utilisateurCourant.voitTout()) {
            selections = selectionRepository.trouverToutes();
        } else {
            String idEntreprise = utilisateurCourant.idEntrepriseObligatoire();
            selections = selectionRepository.trouverToutes().stream()
                    .filter(selection -> chaineRecrutement
                            .entrepriseDeLaSelection(selection.getIdSelection())
                            .map(idEntreprise::equals)
                            .orElse(false))
                    .toList();
        }
        return selections.stream().map(RecrutementController::vue).toList();
    }

    @GetMapping("/selections/{idSelection}")
    @PreAuthorize("hasAnyAuthority('PERM_SELECTION_FAIRE','PERM_SELECTION_CONSULTER')")
    public ApiDtos.SelectionVue consulterSelection(@PathVariable String idSelection) {
        Selection selection = selectionRepository.trouverParId(idSelection)
                .orElseThrow(() -> new SelectionIntrouvableException(idSelection));

        if (!utilisateurCourant.voitTout()) {
            if (!utilisateurCourant.aRole("ENTREPRISE")) {
                throw new AccessDeniedException(
                        "Vous ne pouvez pas consulter cette sélection.");
            }
            utilisateurCourant.exigerEntreprise(
                    chaineRecrutement.entrepriseDeLaSelection(idSelection)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Impossible de déterminer l'entreprise de la sélection "
                                            + idSelection + ".")));
        }
        return vue(selection);
    }

    /** Entretiens d'une sélection : planification, report et annulation (RG-40). */
    @GetMapping("/selections/{idSelection}/entretiens")
    @PreAuthorize("hasAnyAuthority('PERM_SELECTION_FAIRE','PERM_SELECTION_CONSULTER',"
            + "'PERM_SELECTION_PLANIFIER_ENTRETIEN')")
    public List<ApiDtos.EntretienVue> listerEntretiensDeLaSelection(
            @PathVariable String idSelection) {
        selectionRepository.trouverParId(idSelection)
                .orElseThrow(() -> new SelectionIntrouvableException(idSelection));
        if (!utilisateurCourant.voitTout()) {
            utilisateurCourant.exigerEntreprise(
                    entrepriseProprietaireSelection(idSelection));
        }
        return entretienRepository.trouverParSelection(idSelection).stream()
                .map(this::vueEntretien)
                .toList();
    }

    @GetMapping("/entretiens/{idEntretien}")
    @PreAuthorize("hasAnyAuthority('PERM_SELECTION_FAIRE','PERM_SELECTION_CONSULTER',"
            + "'PERM_SELECTION_PLANIFIER_ENTRETIEN')")
    public ApiDtos.EntretienVue consulterEntretien(@PathVariable String idEntretien) {
        Entretien entretien = entretienRepository.trouverParId(idEntretien)
                .orElseThrow(() -> new EntretienIntrouvableException(idEntretien));
        if (!utilisateurCourant.voitTout()) {
            utilisateurCourant.exigerEntreprise(
                    entrepriseProprietaireEntretien(idEntretien));
        }
        return vueEntretien(entretien);
    }

    // ==================== Écritures ====================

    @PostMapping("/candidatures")
    @PreAuthorize("hasAuthority('PERM_CANDIDATURE_DEPOSER')")
    public PostulerResponse postuler(@RequestBody ApiDtos.Postuler corps) {
        // Un diplômé ne peut postuler que pour son propre profil.
        utilisateurCourant.exigerDiplome(corps.idDiplome());

        List<String> idDocuments = corps.documents() == null
                ? List.of()
                : corps.documents().stream()
                        .map(ApiDtos.Document::idDocument)
                        .toList();

        PostulerRequest requete = new PostulerRequest(
                corps.idDiplome(), corps.idOffre(), idDocuments);
        return postulerUseCase.executer(requete);
    }

    /**
     * Téléversement d'une pièce justificative (RG-23). Le fichier est stocké
     * côté serveur et seul son identifiant sera envoyé lors de la postulation.
     */
    @PostMapping(value = "/candidatures/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PERM_CANDIDATURE_DEPOSER')")
    public ApiDtos.Document televerserDocument(
            @RequestParam("idTypeDocument") String idTypeDocument,
            @RequestParam("fichier") MultipartFile fichier) {

        String idDiplome = utilisateurCourant.idDiplomeObligatoire();
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Impossible de lire le document de candidature.", e);
        }

        Document document = televerserDocumentUseCase.executer(
                new TeleverserDocumentRequest(
                        idDiplome, idTypeDocument, fichier.getOriginalFilename(), contenu));
        return new ApiDtos.Document(
                document.getIdDocument(),
                document.getCheminFichier(),
                document.getIdTypeDocument());
    }

    /**
     * Retrait par le diplômé : candidature ou sélection (RG-26). Le statut
     * devient DESISTEE et la phase est enregistrée.
     */
    @PostMapping("/candidatures/{idCandidature}/retirer")
    @PreAuthorize("hasAuthority('PERM_CANDIDATURE_RETIRER')")
    public ApiDtos.CandidatureVue retirerCandidature(
            @PathVariable String idCandidature,
            @RequestBody ApiDtos.RetirerCandidature corps) {

        Candidature candidature = candidatureRepository.trouverParId(idCandidature)
                .orElseThrow(() -> new CandidatureIntrouvableException(idCandidature));
        utilisateurCourant.exigerDiplome(candidature.getIdDiplome());

        Candidature miseAJour = retirerCandidatureUseCase.executer(
                new RetirerCandidatureRequest(
                        idCandidature, candidature.getIdDiplome(), corps.motif()));
        return vue(miseAJour);
    }

    /**
     * Rejet par FONEA après vérification de la recevabilité (RG-23).
     */
    @PostMapping("/candidatures/{idCandidature}/rejeter")
    @PreAuthorize("hasAuthority('PERM_CANDIDATURE_REJETER')")
    public ApiDtos.CandidatureVue rejeterCandidature(
            @PathVariable String idCandidature,
            @RequestBody ApiDtos.RejeterCandidature corps) {

        Candidature miseAJour = rejeterCandidatureUseCase.executer(
                new RejeterCandidatureRequest(
                        idCandidature, agentFoneaCourant.idObligatoire(), corps.motif()));
        return vue(miseAJour);
    }

    @PostMapping("/candidatures/{idCandidature}/preselectionner")
    @PreAuthorize("hasAuthority('PERM_PRESELECTION_FAIRE')")
    public PreselectionnerResponse preselectionner(@PathVariable String idCandidature) {
        PreselectionnerRequest requete = new PreselectionnerRequest(
                idCandidature, agentFoneaCourant.idObligatoire());
        return preselectionnerUseCase.executer(requete);
    }

    @PostMapping("/preselections/{idPreselection}/selectionner")
    @PreAuthorize("hasAuthority('PERM_SELECTION_FAIRE')")
    public SelectionnerResponse selectionner(@PathVariable String idPreselection) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietairePreselection(idPreselection));
        return selectionnerUseCase.executer(new SelectionnerRequest(idPreselection));
    }

    /** Planification du jour et de l'heure de l'entretien (RG-40). */
    @PostMapping("/preselections/{idPreselection}/entretiens")
    @PreAuthorize("hasAuthority('PERM_SELECTION_PLANIFIER_ENTRETIEN')")
    public ApiDtos.EntretienVue planifierEntretien(
            @PathVariable String idPreselection,
            @RequestBody ApiDtos.PlanifierEntretien corps) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietairePreselection(idPreselection));

        EntretienResponse resultat = planifierEntretienUseCase.executer(
                new PlanifierEntretienRequest(
                        idPreselection, corps.dateHeure(), utilisateurCourant.id()));
        return vue(resultat);
    }

    /** Report de l'entretien à un nouveau jour et une nouvelle heure (RG-40). */
    @PostMapping("/entretiens/{idEntretien}/reporter")
    @PreAuthorize("hasAuthority('PERM_SELECTION_PLANIFIER_ENTRETIEN')")
    public ApiDtos.EntretienVue reporterEntretien(
            @PathVariable String idEntretien,
            @RequestBody ApiDtos.ReporterEntretien corps) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietaireEntretien(idEntretien));

        EntretienResponse resultat = reporterEntretienUseCase.executer(
                new ReporterEntretienRequest(
                        idEntretien, corps.dateHeure(), utilisateurCourant.id(),
                        corps.motif()));
        return vue(resultat);
    }

    /** Annulation de l'entretien par l'entreprise (RG-29, RG-40). */
    @PostMapping("/entretiens/{idEntretien}/annuler")
    @PreAuthorize("hasAuthority('PERM_SELECTION_PLANIFIER_ENTRETIEN')")
    public ApiDtos.EntretienVue annulerEntretien(
            @PathVariable String idEntretien,
            @RequestBody ApiDtos.AnnulerEntretien corps) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietaireEntretien(idEntretien));

        EntretienResponse resultat = annulerEntretienUseCase.executer(
                new AnnulerEntretienRequest(
                        idEntretien, utilisateurCourant.id(), corps.motif()));
        return vue(resultat);
    }

    /** Validation de la liste des sélectionnés après entretien (RG-41). */
    @PostMapping("/selections/{idSelection}/valider")
    @PreAuthorize("hasAuthority('PERM_SELECTION_FAIRE')")
    public ApiDtos.SelectionVue validerSelection(@PathVariable String idSelection) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietaireSelection(idSelection));

        ValiderSelectionResponse resultat = validerSelectionUseCase.executer(
                new ValiderSelectionRequest(idSelection, utilisateurCourant.id()));
        return new ApiDtos.SelectionVue(
                resultat.getIdSelection(),
                resultat.getDateSelection(),
                resultat.getStatutSelection() != null
                        ? resultat.getStatutSelection().name() : null,
                resultat.getIdPreselection(),
                null,
                null,
                null);
    }

    /** Annulation d'une sélection par l'entreprise (RG-28, RG-29). */
    @PostMapping("/selections/{idSelection}/annuler")
    @PreAuthorize("hasAuthority('PERM_SELECTION_ANNULER')")
    public ApiDtos.SelectionVue annulerSelection(
            @PathVariable String idSelection,
            @RequestBody ApiDtos.AnnulerSelection corps) {
        utilisateurCourant.exigerEntreprise(
                entrepriseProprietaireSelection(idSelection));

        Selection selection = annulerSelectionUseCase.executer(
                new AnnulerSelectionRequest(
                        idSelection, utilisateurCourant.id(), corps.motif()));
        return vue(selection);
    }

    // ==================== Helpers ====================

    private String entrepriseProprietaireCandidature(String idCandidature) {
        return chaineRecrutement.entrepriseDeLaCandidature(idCandidature)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de la candidature "
                                + idCandidature + "."));
    }

    private String entrepriseProprietaireOffre(String idOffre) {
        return chaineRecrutement.entrepriseDeLOffre(idOffre)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de l'offre "
                                + idOffre + "."));
    }

    private String entrepriseProprietairePreselection(String idPreselection) {
        return chaineRecrutement.entrepriseDeLaPreselection(idPreselection)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de la présélection "
                                + idPreselection + "."));
    }

    private String entrepriseProprietaireSelection(String idSelection) {
        return chaineRecrutement.entrepriseDeLaSelection(idSelection)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de la sélection "
                                + idSelection + "."));
    }

    private String entrepriseProprietaireEntretien(String idEntretien) {
        return chaineRecrutement.entrepriseDeLEntretien(idEntretien)
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de l'entretien "
                                + idEntretien + "."));
    }

    private static ApiDtos.CandidatureVue vue(Candidature candidature) {
        List<ApiDtos.Document> documents = candidature.getDocuments() == null
                ? List.of()
                : candidature.getDocuments().stream()
                        .map(document -> new ApiDtos.Document(
                                document.getIdDocument(),
                                document.getCheminFichier(),
                                document.getIdTypeDocument()))
                        .toList();
        return new ApiDtos.CandidatureVue(
                candidature.getIdCandidature(),
                candidature.getDateDepot(),
                candidature.getStatutCandidature() != null
                        ? candidature.getStatutCandidature().name() : null,
                candidature.getIdDiplome(),
                candidature.getIdPublication(),
                documents,
                candidature.getIdAuteurAnnulation(),
                candidature.getDateAnnulation(),
                candidature.getMotifAnnulation(),
                candidature.getPhaseAnnulation() != null
                        ? candidature.getPhaseAnnulation().name() : null,
                candidature.getIdAuteurRejet(),
                candidature.getDateRejet(),
                candidature.getMotifRejet());
    }

    private static ApiDtos.PreselectionVue vue(Preselection preselection) {
        return new ApiDtos.PreselectionVue(
                preselection.getIdPreselection(),
                preselection.getDatePreselection(),
                preselection.getStatutPreselection() != null
                        ? preselection.getStatutPreselection().name() : null,
                preselection.getIdAgent(),
                preselection.getIdCandidature(),
                preselection.getIdLot(),
                preselection.getDateValidation(),
                preselection.getDateFinValidite());
    }

    private static ApiDtos.LotPreselectionVue vue(LotPreselection lot) {
        return new ApiDtos.LotPreselectionVue(
                lot.getIdLot(),
                lot.getIdOffre(),
                lot.getIdAgent(),
                lot.getQuota(),
                lot.getStatut() != null ? lot.getStatut().name() : null,
                lot.getDateValidation(),
                lot.getIdCandidatures());
    }

    private static ApiDtos.AffectationPreselection vue(AffectationPreselection affectation) {
        return new ApiDtos.AffectationPreselection(
                affectation.getIdAgent(), affectation.getIdCandidatures());
    }

    private static ApiDtos.SelectionVue vue(Selection selection) {
        return new ApiDtos.SelectionVue(
                selection.getIdSelection(),
                selection.getDateSelection(),
                selection.getStatutSelection() != null
                        ? selection.getStatutSelection().name() : null,
                selection.getIdPreselection(),
                selection.getIdAuteurAnnulation(),
                selection.getDateAnnulation(),
                selection.getMotifAnnulation());
    }

    private ApiDtos.EntretienVue vueEntretien(Entretien entretien) {
        String idPreselection = selectionRepository
                .trouverParId(entretien.getIdSelection())
                .map(Selection::getIdPreselection)
                .orElse(null);
        return new ApiDtos.EntretienVue(
                entretien.getIdEntretien(),
                entretien.getIdSelection(),
                idPreselection,
                entretien.getDateHeure(),
                entretien.getStatut() != null ? entretien.getStatut().name() : null,
                entretien.getIdAuteur(),
                entretien.getMotif());
    }

    private static ApiDtos.EntretienVue vue(EntretienResponse entretien) {
        return new ApiDtos.EntretienVue(
                entretien.getIdEntretien(),
                entretien.getIdSelection(),
                entretien.getIdPreselection(),
                entretien.getDateHeure(),
                entretien.getStatutEntretien() != null
                        ? entretien.getStatutEntretien().name() : null,
                entretien.getIdAuteur(),
                entretien.getMotif());
    }
}
