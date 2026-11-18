package fonea.ped.useCase.UseCaseConvention.ports;

/**
 * Port de stockage des PDF de convention (RG-02).
 *
 * <p>Le contenu est écrit par l'infrastructure ; le cas d'usage ne connaît
 * que le chemin retourné et l'empreinte SHA-256 calculée.</p>
 */
public interface StockagePdf {

    FichierStocke stocker(String idConvention, String nomFichier, byte[] contenu);

    byte[] lire(String chemin);

    record FichierStocke(String chemin, String hash) {
    }
}
