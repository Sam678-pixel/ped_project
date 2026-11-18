package fonea.ped.useCase.useCaseMiseEnStage.UseCase.mettreEnStage;

import java.time.LocalDate;

/**
 * Demande de mise en stage. L'entreprise est déduite de la sélection : FONEA
 * décide, l'entreprise n'est jamais fournie par l'appelant (RG-43).
 */
public class MettreEnStageRequest {

    private final String idSelection;
    private final LocalDate dateDebut;
    private final LocalDate dateFinStage;

    public MettreEnStageRequest(String idSelection,
                                LocalDate dateDebut,
                                LocalDate dateFinStage) {
        this.idSelection = idSelection;
        this.dateDebut = dateDebut;
        this.dateFinStage = dateFinStage;
    }

    public String getIdSelection() { return idSelection; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFinStage() { return dateFinStage; }
}
