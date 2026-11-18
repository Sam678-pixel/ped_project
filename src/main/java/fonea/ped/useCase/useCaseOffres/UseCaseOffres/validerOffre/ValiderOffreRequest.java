package fonea.ped.useCase.useCaseOffres.UseCaseOffres.validerOffre;

import java.time.LocalDate;

public class ValiderOffreRequest {

    private final String idOffre;
    private final int version;
    private final String idValidateur;
    private final String idAgent;
    private final LocalDate dateCloture;

    public ValiderOffreRequest(String idOffre, int version, String idValidateur,
                               String idAgent, LocalDate dateCloture) {
        this.idOffre = idOffre;
        this.version = version;
        this.idValidateur = idValidateur;
        this.idAgent = idAgent;
        this.dateCloture = dateCloture;
    }

    public String getIdOffre() { return idOffre; }
    public int getVersion() { return version; }
    public String getIdValidateur() { return idValidateur; }
    public String getIdAgent() { return idAgent; }
    public LocalDate getDateCloture() { return dateCloture; }
}
