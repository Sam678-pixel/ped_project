package fonea.ped.useCase.useCaseOffres.UseCaseOffres.modifierOffre;

import java.time.LocalDate;
import java.util.List;

public class ModifierOffreRequest {

    private final String idOffre;
    private final int version;
    private final String intitule;
    private final String description;
    private final String villeStage;
    private final Integer duree;
    private final Integer nbrePlaces;
    private final String idConvention;
    private final String idDomaine;
    private final String idPoste;
    private final LocalDate dateCloture;
    private final List<String> idsCompetences;
    private final List<String> idsCriteres;
    private final List<String> idsPrerequis;
    private final List<String> idsQualifications;

    public ModifierOffreRequest(String idOffre, int version, String intitule,
                                String description, String villeStage, Integer duree,
                                Integer nbrePlaces, String idConvention, String idDomaine,
                                String idPoste, LocalDate dateCloture,
                                List<String> idsCompetences, List<String> idsCriteres,
                                List<String> idsPrerequis, List<String> idsQualifications) {
        this.idOffre = idOffre;
        this.version = version;
        this.intitule = intitule;
        this.description = description;
        this.villeStage = villeStage;
        this.duree = duree;
        this.nbrePlaces = nbrePlaces;
        this.idConvention = idConvention;
        this.idDomaine = idDomaine;
        this.idPoste = idPoste;
        this.dateCloture = dateCloture;
        this.idsCompetences = idsCompetences;
        this.idsCriteres = idsCriteres;
        this.idsPrerequis = idsPrerequis;
        this.idsQualifications = idsQualifications;
    }

    public String getIdOffre() { return idOffre; }
    public int getVersion() { return version; }
    public String getIntitule() { return intitule; }
    public String getDescription() { return description; }
    public String getVilleStage() { return villeStage; }
    public Integer getDuree() { return duree; }
    public Integer getNbrePlaces() { return nbrePlaces; }
    public String getIdConvention() { return idConvention; }
    public String getIdDomaine() { return idDomaine; }
    public String getIdPoste() { return idPoste; }
    public LocalDate getDateCloture() { return dateCloture; }
    public List<String> getIdsCompetences() { return idsCompetences; }
    public List<String> getIdsCriteres() { return idsCriteres; }
    public List<String> getIdsPrerequis() { return idsPrerequis; }
    public List<String> getIdsQualifications() { return idsQualifications; }
}
