package fonea.ped.usecase.miseEnStage;

import fonea.ped.entity.MiseEnStage.MotifDecrochage;

public class DeclarerDecrochageRequest {

    private final String idMiseStage;
    private final MotifDecrochage raison;
    private final String idEntreprise;
    private final String idAuteur;

    public DeclarerDecrochageRequest(String idMiseStage,
                                     MotifDecrochage raison,
                                     String idEntreprise,
                                     String idAuteur) {
        this.idMiseStage = idMiseStage;
        this.raison = raison;
        this.idEntreprise = idEntreprise;
        this.idAuteur = idAuteur;
    }

    public String getIdMiseStage() { return idMiseStage; }
    public MotifDecrochage getRaison() { return raison; }
    public String getIdEntreprise() { return idEntreprise; }
    public String getIdAuteur() { return idAuteur; }
}

