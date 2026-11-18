package fonea.ped.useCase.useCaseInsertion.useCase.refuserContrat;

public class RefuserContratRequest {

    private final String idContrat;
    private final String motif;

    public RefuserContratRequest(String idContrat, String motif) {
        this.idContrat = idContrat;
        this.motif = motif;
    }

    public String getIdContrat() { return idContrat; }
    public String getMotif() { return motif; }
}
