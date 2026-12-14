package fonea.ped.usecase.convention;

import java.time.LocalDate;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Programme;
import fonea.ped.entity.convention.model.StatutConvention;
import fonea.ped.usecase.convention.ConventionRepository;
import fonea.ped.usecase.parametres.ProgrammeRepository;
import fonea.ped.usecase.StockagePdf;
import fonea.ped.usecase.entreprise.EntrepriseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enregistrement d'une convention.
 *
 * <p>RG-02 : la convention est un PDF signÃ©, tÃ©lÃ©versÃ© Ã  l'enregistrement, et
 * passe Ã  ACTIVE dÃ¨s sa crÃ©ation. RG-03 : tous les champs obligatoires, PDF
 * compris, doivent Ãªtre renseignÃ©s.</p>
 */
@Service
@Transactional
public class CreerConventionUseCase {

    private final ConventionRepository conventionRepository;
    private final ProgrammeRepository programmeRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StockagePdf stockagePdf;

    public CreerConventionUseCase(ConventionRepository conventionRepository,
                                  ProgrammeRepository programmeRepository,
                                  EntrepriseRepository entrepriseRepository,
                                  StockagePdf stockagePdf) {
        this.conventionRepository = conventionRepository;
        this.programmeRepository = programmeRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stockagePdf = stockagePdf;
    }

    public CreerConventionResponse executer(CreerConventionRequest request) {

        // 1. Validation des donnÃ©es d'entrÃ©e (RG-03)
        if (request.getDateEffet() == null) {
            throw new IllegalArgumentException("La date d'effet est obligatoire.");
        }
        if (request.getDateEffet().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date d'effet ne peut pas Ãªtre dans le passÃ©.");
        }
        if (request.getTauxFonea() == null || request.getTauxFonea() < 0) {
            throw new IllegalArgumentException("Le taux FONEA doit Ãªtre positif.");
        }
        if (request.getTauxEntreprise() == null || request.getTauxEntreprise() < 0) {
            throw new IllegalArgumentException("Le taux Entreprise doit Ãªtre positif.");
        }
        if (request.getTypeConvention() == null) {
            throw new IllegalArgumentException("Le type de convention est obligatoire.");
        }
        if (request.getIdEntreprise() == null || request.getIdEntreprise().isBlank()) {
            throw new IllegalArgumentException("L'entreprise est obligatoire.");
        }
        if (request.getIdProgramme() == null || request.getIdProgramme().isBlank()) {
            throw new IllegalArgumentException("Le programme est obligatoire.");
        }
        if (request.getContenuPdf() == null || request.getContenuPdf().length == 0) {
            throw new IllegalArgumentException("Le PDF signÃ© de la convention est obligatoire.");
        }
        if (!commenceParSignaturePdf(request.getContenuPdf())) {
            throw new IllegalArgumentException("Le fichier fourni n'est pas un PDF.");
        }

        // 2. VÃ©rifier l'existence du programme
        Programme programme = programmeRepository.trouverParId(request.getIdProgramme())
                .orElseThrow(() -> new IllegalStateException(
                        "Le programme avec l'id " + request.getIdProgramme() + " n'existe pas."));

        // 3. VÃ©rifier l'existence de l'entreprise
        boolean entrepriseExiste = entrepriseRepository.existeParId(request.getIdEntreprise());
        if (!entrepriseExiste) {
            throw new IllegalStateException(
                    "L'entreprise avec l'id " + request.getIdEntreprise() + " n'existe pas.");
        }

        // 4. Stocker le PDF signÃ© et calculer son empreinte
        String nouvelId = conventionRepository.prochainId();
        StockagePdf.FichierStocke fichier = stockagePdf.stocker(
                nouvelId, request.getNomFichierPdf(), request.getContenuPdf());

        // 5. CrÃ©ation de l'entitÃ© mÃ©tier : ACTIVE dÃ¨s l'enregistrement (RG-02)
        Convention convention = new Convention(
                nouvelId,
                request.getDateEffet(),
                request.getTauxFonea(),
                request.getTauxEntreprise(),
                StatutConvention.ACTIVE,
                request.getTypeConvention(),
                request.getIdEntreprise(),
                fichier.chemin(),
                fichier.hash()
        );

        // 6. Persistance via le port
        conventionRepository.sauvegarder(convention);

        // 7. Construction de la rÃ©ponse
        return new CreerConventionResponse(
                convention.getIdConvention(),
                convention.getDateEffet(),
                convention.getTauxFonea(),
                convention.getTauxEntreprise(),
                convention.getStatutConvention(),
                programme.getIdProgramme(),
                request.getIdEntreprise(),
                convention.getHashPdf()
        );
    }

    private static boolean commenceParSignaturePdf(byte[] contenu) {
        return contenu.length >= 4
                && contenu[0] == '%'
                && contenu[1] == 'P'
                && contenu[2] == 'D'
                && contenu[3] == 'F';
    }
}



