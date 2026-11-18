package fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat;

import java.time.LocalDate;

import fonea.ped.domain.insertion.StatutContrat;

public class AccepterContratResponse {

    private final String idContrat;
    private final String idInsertion;
    private final StatutContrat statutContrat;
    private final LocalDate dateReponse;

    public AccepterContratResponse(String idContrat,
                                   String idInsertion,
                                   StatutContrat statutContrat,
                                   LocalDate dateReponse) {
        this.idContrat = idContrat;
        this.idInsertion = idInsertion;
        this.statutContrat = statutContrat;
        this.dateReponse = dateReponse;
    }

    public String getIdContrat() { return idContrat; }
    public String getIdInsertion() { return idInsertion; }
    public StatutContrat getStatutContrat() { return statutContrat; }
    public LocalDate getDateReponse() { return dateReponse; }
}
