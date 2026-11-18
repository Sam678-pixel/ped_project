package fonea.ped.useCase.useCaseInsertion.useCase.accepterContrat;

public class AccepterContratRequest {

    private final String idContrat;

    public AccepterContratRequest(String idContrat) {
        this.idContrat = idContrat;
    }

    public String getIdContrat() { return idContrat; }
}
