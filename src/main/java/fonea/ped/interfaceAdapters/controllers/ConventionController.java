package fonea.ped.interfaceAdapters.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.StatutConvention;
import fonea.ped.domain.convention.model.TypeConvention;
import fonea.ped.domain.exceptions.ConventionIntrouvableException;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapters.controllers.dto.ApiDtos;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.UseCaseConvention.ports.StockagePdf;
import fonea.ped.useCase.UseCaseConvention.useCase.creerConvention.CreerConventionRequest;
import fonea.ped.useCase.UseCaseConvention.useCase.creerConvention.CreerConventionResponse;
import fonea.ped.useCase.UseCaseConvention.useCase.creerConvention.CreerConventionUseCase;
import fonea.ped.useCase.UseCaseConvention.useCase.resilierConvention.ResilierConventionRequest;
import fonea.ped.useCase.UseCaseConvention.useCase.resilierConvention.ResilierConventionResponse;
import fonea.ped.useCase.UseCaseConvention.useCase.resilierConvention.ResilierConventionUseCase;
import fonea.ped.useCase.UseCaseConvention.useCase.supprimerConvention.SupprimerConventionUseCase;
import fonea.ped.useCase.UseCaseConvention.useCase.validerConvention.ValiderConventionRequest;
import fonea.ped.useCase.UseCaseConvention.useCase.validerConvention.ValiderConventionResponse;
import fonea.ped.useCase.UseCaseConvention.useCase.validerConvention.ValiderConventionUseCase;

/**
 * API du cycle de vie des conventions :
 * enregistrement du PDF signé → consultation / téléchargement →
 * résiliation éventuelle (RG-02, RG-04, RG-06).
 */
@RestController
@RequestMapping("/api/conventions")
public class ConventionController {

    private final CreerConventionUseCase creerConventionUseCase;
    private final ValiderConventionUseCase validerConventionUseCase;
    private final ResilierConventionUseCase resilierConventionUseCase;
    private final SupprimerConventionUseCase supprimerConventionUseCase;
    private final ConventionRepository conventionRepository;
    private final StockagePdf stockagePdf;
    private final UtilisateurCourant utilisateurCourant;

    public ConventionController(CreerConventionUseCase creerConventionUseCase,
                                ValiderConventionUseCase validerConventionUseCase,
                                ResilierConventionUseCase resilierConventionUseCase,
                                SupprimerConventionUseCase supprimerConventionUseCase,
                                ConventionRepository conventionRepository,
                                StockagePdf stockagePdf,
                                UtilisateurCourant utilisateurCourant) {
        this.creerConventionUseCase = creerConventionUseCase;
        this.validerConventionUseCase = validerConventionUseCase;
        this.resilierConventionUseCase = resilierConventionUseCase;
        this.supprimerConventionUseCase = supprimerConventionUseCase;
        this.conventionRepository = conventionRepository;
        this.stockagePdf = stockagePdf;
        this.utilisateurCourant = utilisateurCourant;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_CONVENTION_CONSULTER')")
    public List<ApiDtos.ConventionVue> lister() {
        List<Convention> conventions = utilisateurCourant.voitTout()
                ? conventionRepository.trouverToutes()
                : conventionRepository.trouverParEntreprise(
                        utilisateurCourant.idEntrepriseObligatoire());
        return conventions.stream().map(ConventionController::vue).toList();
    }

    @GetMapping("/{idConvention}")
    @PreAuthorize("hasAuthority('PERM_CONVENTION_CONSULTER')")
    public ApiDtos.ConventionVue consulter(@PathVariable String idConvention) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));
        utilisateurCourant.exigerEntreprise(convention.getIdEntreprise());
        return vue(convention);
    }

    @GetMapping("/{idConvention}/pdf")
    @PreAuthorize("hasAnyAuthority('PERM_CONVENTION_TELECHARGER', 'PERM_CONVENTION_CONSULTER')")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable String idConvention) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));
        utilisateurCourant.exigerEntreprise(convention.getIdEntreprise());

        byte[] contenu = stockagePdf.lire(convention.getCheminPdf());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"convention-" + convention.getIdConvention() + ".pdf\"")
                .body(contenu);
    }

    /**
     * Enregistrement d'une convention : le PDF signé est obligatoire (RG-02).
     * La partie JSON décrit la convention, la partie {@code fichier} porte le
     * PDF. Le statut n'est jamais choisi par le client.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PERM_CONVENTION_CREER')")
    public CreerConventionResponse creer(
            @RequestPart("convention") ApiDtos.CreerConvention corps,
            @RequestPart("fichier") MultipartFile fichier) {

        String idEntreprise = corps.idEntreprise() != null
                ? corps.idEntreprise()
                : utilisateurCourant.idEntrepriseObligatoire();
        utilisateurCourant.exigerEntreprise(idEntreprise);

        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire le PDF de la convention.", e);
        }

        CreerConventionRequest requete = new CreerConventionRequest(
                corps.dateEffet(),
                corps.tauxFonea(),
                corps.tauxEntreprise(),
                idEntreprise,
                new TypeConvention(corps.idTypeConvention()),
                corps.idProgramme(),
                contenu,
                fichier.getOriginalFilename());

        return creerConventionUseCase.executer(requete);
    }

    @PostMapping("/{idConvention}/valider")
    @PreAuthorize("hasAuthority('PERM_CONVENTION_ACTIVER')")
    public ValiderConventionResponse valider(@PathVariable String idConvention) {
        return validerConventionUseCase.executer(new ValiderConventionRequest(idConvention));
    }

    @PostMapping("/{idConvention}/resilier")
    @PreAuthorize("hasAuthority('PERM_CONVENTION_RESILIER')")
    public ResilierConventionResponse resilier(@PathVariable String idConvention,
                                               @RequestBody ApiDtos.ResilierConvention corps) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));
        utilisateurCourant.exigerEntreprise(convention.getIdEntreprise());
        exigerInitiateurResiliation();

        // L'initiateur est toujours l'utilisateur authentifié (RG-04) : une
        // valeur fournie par le client ne doit pas pouvoir être falsifiée.
        ResilierConventionRequest requete = new ResilierConventionRequest(
                idConvention,
                corps.idMotifResiliation(),
                corps.precision(),
                utilisateurCourant.id());
        return resilierConventionUseCase.executer(requete);
    }

    /**
     * RG-08 : suppression d'une convention. Refusée dès qu'une offre y est
     * rattachée, quel que soit son statut.
     */
    @DeleteMapping("/{idConvention}")
    @PreAuthorize("hasAuthority('PERM_CONVENTION_SUPPRIMER')")
    public ResponseEntity<Void> supprimer(@PathVariable String idConvention) {
        Convention convention = conventionRepository.trouverParId(idConvention)
                .orElseThrow(() -> new ConventionIntrouvableException(idConvention));
        utilisateurCourant.exigerEntreprise(convention.getIdEntreprise());
        supprimerConventionUseCase.executer(idConvention);
        return ResponseEntity.noContent().build();
    }

    /**
     * RG-04 : seuls le DG et l'entreprise propriétaire peuvent résilier.
     * L'administrateur reste superutilisateur.
     */
    private void exigerInitiateurResiliation() {
        if (utilisateurCourant.estAdmin() || utilisateurCourant.aRole("DG")) {
            return;
        }
        if (utilisateurCourant.idEntreprise().isPresent()) {
            return;
        }
        throw new AccessDeniedException(
                "Seul le DG ou l'entreprise propriétaire peut résilier une convention.");
    }

    private static ApiDtos.ConventionVue vue(Convention convention) {
        return new ApiDtos.ConventionVue(
                convention.getIdConvention(),
                convention.getDateEffet(),
                convention.getTauxFonea(),
                convention.getTauxEntreprise(),
                convention.getStatutConvention() != null
                        ? convention.getStatutConvention().name() : null,
                convention.getTypeConvention() != null
                        ? convention.getTypeConvention().getIdTypeConvention() : null,
                convention.getIdEntreprise(),
                convention.getHashPdf());
    }
}
