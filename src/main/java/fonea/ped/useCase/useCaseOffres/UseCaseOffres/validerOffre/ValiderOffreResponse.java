package fonea.ped.useCase.useCaseOffres.UseCaseOffres.validerOffre;

import java.time.LocalDate;

import fonea.ped.domain.Offres.StatutOffre;

public class ValiderOffreResponse {

    private final String idPublication;
    private final String idOffre;
    private final LocalDate datePublication;
    private final LocalDate dateCloture;
    private final StatutOffre statutOffre;
    private final boolean premierePublication;

    public ValiderOffreResponse(String idPublication, String idOffre,
                                LocalDate datePublication, LocalDate dateCloture,
                                StatutOffre statutOffre, boolean premierePublication) {
        this.idPublication = idPublication;
        this.idOffre = idOffre;
        this.datePublication = datePublication;
        this.dateCloture = dateCloture;
        this.statutOffre = statutOffre;
        this.premierePublication = premierePublication;
    }

    public String getIdPublication() { return idPublication; }
    public String getIdOffre() { return idOffre; }
    public LocalDate getDatePublication() { return datePublication; }
    public LocalDate getDateCloture() { return dateCloture; }
    public StatutOffre getStatutOffre() { return statutOffre; }
    public boolean isPremierePublication() { return premierePublication; }
}
