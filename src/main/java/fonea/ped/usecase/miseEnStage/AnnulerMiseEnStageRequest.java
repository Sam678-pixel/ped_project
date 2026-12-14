package fonea.ped.usecase.miseEnStage;

public class AnnulerMiseEnStageRequest {

    private final String idMiseStage;
    private final String idAuteur;
    private final String motif;

    public AnnulerMiseEnStageRequest(String idMiseStage, String idAuteur, String motif) {
        this.idMiseStage = idMiseStage;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    public String getIdMiseStage() { return idMiseStage; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }
}

