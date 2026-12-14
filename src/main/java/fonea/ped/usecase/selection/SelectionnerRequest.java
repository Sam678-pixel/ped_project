package fonea.ped.usecase.selection;

public class SelectionnerRequest {
	
	private final String idPreselection;

    public SelectionnerRequest(String idPreselection) {
        this.idPreselection = idPreselection;
    }

    public String getIdPreselection() { return idPreselection; }
}

