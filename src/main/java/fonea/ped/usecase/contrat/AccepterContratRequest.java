package fonea.ped.usecase.contrat;

public class AccepterContratRequest {

    private final String idContrat;

    public AccepterContratRequest(String idContrat) {
        this.idContrat = idContrat;
    }

    public String getIdContrat() { return idContrat; }
}

