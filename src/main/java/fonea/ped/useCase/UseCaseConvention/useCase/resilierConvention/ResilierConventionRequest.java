package fonea.ped.useCase.UseCaseConvention.useCase.resilierConvention;

public class ResilierConventionRequest {

    private final String idConvention;
    private final String idMotifResiliation;
    private final String precision;
    private final String initiateur;

    public ResilierConventionRequest(String idConvention, String idMotifResiliation,
                                     String precision, String initiateur) {
        this.idConvention = idConvention;
        this.idMotifResiliation = idMotifResiliation;
        this.precision = precision;
        this.initiateur = initiateur;
    }

    public String getIdConvention() { return idConvention; }
    public String getIdMotifResiliation() { return idMotifResiliation; }
    public String getPrecision() { return precision; }
    public String getInitiateur() { return initiateur; }
}
