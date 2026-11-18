package fonea.ped.useCase.useCaseOffres.UseCaseOffres.creerOffre;

import java.time.LocalDate;
import java.util.List;

public class CreerOffreRequest {
	// Infos de l'offre
    private final String intitule;
    private final String description;
    private final String villeStage;
    private final Integer duree;
    private final Integer nbrePlaces;
    private final LocalDate dateCloture;

    // Références obligatoires
    private final String idConvention;
    private final String idDomaine;
    private final String idPoste;
    private final String idMetier;
    private final String idSecteur;
    /** Conservé pour compatibilité ; l'entreprise est déduite de la convention. */
    private final String idEntreprise;

    // Références multiples (facultatives)
    private final List<String> idsCompetences;
    private final List<String> idsCriteres;
    private final List<String> idsPrerequis;
    private final List<String> idsQualifications;

    /** Constructeur historique (sans date de clôture) conservé pour les appels existants. */
    public CreerOffreRequest(String intitule,
                             String description,
                             String villeStage,
                             Integer duree,
                             Integer nbrePlaces,
                             String idConvention,
                             String idDomaine,
                             String idPoste,
                             String idMetier,
                             String idSecteur,
                             String idEntreprise,
                             List<String> idsCompetences,
                             List<String> idsCriteres,
                             List<String> idsPrerequis,
                             List<String> idsQualifications) {
        this(intitule, description, villeStage, duree, nbrePlaces, null,
                idConvention, idDomaine, idPoste, idMetier, idSecteur, idEntreprise,
                idsCompetences, idsCriteres, idsPrerequis, idsQualifications);
    }

    public CreerOffreRequest(String intitule,
                             String description,
                             String villeStage,
                             Integer duree,
                             Integer nbrePlaces,
                             LocalDate dateCloture,
                             String idConvention,
                             String idDomaine,
                             String idPoste,
                             String idMetier,
                             String idSecteur,
                             String idEntreprise,
                             List<String> idsCompetences,
                             List<String> idsCriteres,
                             List<String> idsPrerequis,
                             List<String> idsQualifications) {
        this.intitule = intitule;
        this.description = description;
        this.villeStage = villeStage;
        this.duree = duree;
        this.nbrePlaces = nbrePlaces;
        this.dateCloture = dateCloture;
        this.idConvention = idConvention;
        this.idDomaine = idDomaine;
        this.idPoste = idPoste;
        this.idMetier = idMetier;
        this.idSecteur = idSecteur;
        this.idEntreprise = idEntreprise;
        this.idsCompetences = idsCompetences;
        this.idsCriteres = idsCriteres;
        this.idsPrerequis = idsPrerequis;
        this.idsQualifications = idsQualifications;
    }

    public String getIntitule() { return intitule; }
    public String getDescription() { return description; }
    public String getVilleStage() { return villeStage; }
    public Integer getDuree() { return duree; }
    public Integer getNbrePlaces() { return nbrePlaces; }
    public LocalDate getDateCloture() { return dateCloture; }
    public String getIdConvention() { return idConvention; }
    public String getIdDomaine() { return idDomaine; }
    public String getIdPoste() { return idPoste; }
    public String getIdMetier() { return idMetier; }
    public String getIdSecteur() { return idSecteur; }
    public String getIdEntreprise() { return idEntreprise; }
    public List<String> getIdsCompetences() { return idsCompetences; }
    public List<String> getIdsCriteres() { return idsCriteres; }
    public List<String> getIdsPrerequis() { return idsPrerequis; }
    public List<String> getIdsQualifications() { return idsQualifications; }
}
