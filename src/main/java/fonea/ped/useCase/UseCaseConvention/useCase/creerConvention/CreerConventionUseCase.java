package fonea.ped.useCase.UseCaseConvention.useCase.creerConvention;

import java.time.LocalDate;

import fonea.ped.domain.convention.model.Convention;
import fonea.ped.domain.convention.model.Programme;
import fonea.ped.domain.convention.model.StatutConvention;
import fonea.ped.useCase.UseCaseConvention.ports.ConventionRepository;
import fonea.ped.useCase.UseCaseConvention.ports.ProgrammeRepository;
import fonea.ped.useCase.UseCaseConvention.ports.StockagePdf;
import fonea.ped.useCase.useCaseEntreprise.port.EntrepriseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enregistrement d'une convention.
 *
 * <p>RG-02 : la convention est un PDF signé, téléversé à l'enregistrement, et
 * passe à ACTIVE dès sa création. RG-03 : tous les champs obligatoires, PDF
 * compris, doivent être renseignés.</p>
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

        // 1. Validation des données d'entrée (RG-03)
        if (request.getDateEffet() == null) {
            throw new IllegalArgumentException("La date d'effet est obligatoire.");
        }
        if (request.getDateEffet().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date d'effet ne peut pas être dans le passé.");
        }
        if (request.getTauxFonea() == null || request.getTauxFonea() < 0) {
            throw new IllegalArgumentException("Le taux FONEA doit être positif.");
        }
        if (request.getTauxEntreprise() == null || request.getTauxEntreprise() < 0) {
            throw new IllegalArgumentException("Le taux Entreprise doit être positif.");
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
            throw new IllegalArgumentException("Le PDF signé de la convention est obligatoire.");
        }
        if (!commenceParSignaturePdf(request.getContenuPdf())) {
            throw new IllegalArgumentException("Le fichier fourni n'est pas un PDF.");
        }

        // 2. Vérifier l'existence du programme
        Programme programme = programmeRepository.trouverParId(request.getIdProgramme())
                .orElseThrow(() -> new IllegalStateException(
                        "Le programme avec l'id " + request.getIdProgramme() + " n'existe pas."));

        // 3. Vérifier l'existence de l'entreprise
        boolean entrepriseExiste = entrepriseRepository.existeParId(request.getIdEntreprise());
        if (!entrepriseExiste) {
            throw new IllegalStateException(
                    "L'entreprise avec l'id " + request.getIdEntreprise() + " n'existe pas.");
        }

        // 4. Stocker le PDF signé et calculer son empreinte
        String nouvelId = conventionRepository.prochainId();
        StockagePdf.FichierStocke fichier = stockagePdf.stocker(
                nouvelId, request.getNomFichierPdf(), request.getContenuPdf());

        // 5. Création de l'entité métier : ACTIVE dès l'enregistrement (RG-02)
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

        // 7. Construction de la réponse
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
