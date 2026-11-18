package fonea.ped.useCase.useCaseRecrutement.useCase.repartirPreselection;

import java.util.List;

import fonea.ped.domain.recrutement.LotPreselection;

/** Lots réellement enregistrés après ajustement de la répartition (RG-31). */
public class RepartirPreselectionResponse {

    private final String idOffre;
    private final List<LotPreselection> lots;

    public RepartirPreselectionResponse(String idOffre, List<LotPreselection> lots) {
        this.idOffre = idOffre;
        this.lots = lots == null ? List.of() : List.copyOf(lots);
    }

    public String getIdOffre() { return idOffre; }
    public List<LotPreselection> getLots() { return lots; }
}
