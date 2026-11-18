package fonea.ped.useCase.useCaseInsertion.useCase.refuserContrat;

import java.time.LocalDate;

import fonea.ped.domain.insertion.StatutContrat;

public class RefuserContratResponse {

    private final String idContrat;
    private final String idInsertion;
    private final StatutContrat statutContrat;
    private final LocalDate dateReponse;
    private final String motif;

    public RefuserContratResponse(String idContrat,
                                  String idInsertion,
                                  StatutContrat statutContrat,
                                  LocalDate dateReponse,
                                  String motif) {
        this.idContrat = idContrat;
        this.idInsertion = idInsertion;
        this.statutContrat = statutContrat;
        this.dateReponse = dateReponse;
        this.motif = motif;
    }

    public String getIdContrat() { return idContrat; }
    public String getIdInsertion() { return idInsertion; }
    public StatutContrat getStatutContrat() { return statutContrat; }
    public LocalDate getDateReponse() { return dateReponse; }
    public String getMotif() { return motif; }
}
