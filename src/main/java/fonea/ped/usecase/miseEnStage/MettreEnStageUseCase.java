package fonea.ped.usecase.miseEnStage;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.MiseEnStage.MiseEnStage;
import fonea.ped.entity.MiseEnStage.StatutStage;
import fonea.ped.entity.exceptions.CandidatureIntrouvableException;
import fonea.ped.entity.exceptions.CandidatureNonSelectionneeException;
import fonea.ped.entity.exceptions.DatesStageInvalidesException;
import fonea.ped.entity.exceptions.DiplomeDejaEnStageException;
import fonea.ped.entity.exceptions.DureeStageDepasseeException;
import fonea.ped.entity.exceptions.MiseEnStageDejaExistanteException;
import fonea.ped.entity.exceptions.PreselectionIntrouvableException;
import fonea.ped.entity.exceptions.SelectionIntrouvableException;
import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.MotifsCandidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.Selection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;
import fonea.ped.usecase.ChaineRecrutement;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Cas d'usage « mettre en stage », décidé par un responsable FONEA (RG-43).
 *
 * <p>La sélection doit être confirmée après entretien. Le diplômé ne peut avoir
 * qu'une seule mise en stage active (RG-44, RG-48) : sa mise en stage rend
 * caduques ses autres présélections et sélections. Une période dure au maximum
 * trois mois (RG-46).</p>
 */
@Service
@Transactional
public class MettreEnStageUseCase {

    private static final String MOTIF_CADUCITE =
            MotifsCandidature.MISE_EN_STAGE_AILLEURS;

    private final SelectionRepository selectionRepository;
    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final MiseEnStageRepository miseEnStageRepository;
    private final ChaineRecrutement chaineRecrutement;
    private final NotificationsRecrutement notifications;

    public MettreEnStageUseCase(SelectionRepository selectionRepository,
                                PreselectionRepository preselectionRepository,
                                CandidatureRepository candidatureRepository,
                                MiseEnStageRepository miseEnStageRepository,
                                ChaineRecrutement chaineRecrutement,
                                NotificationsRecrutement notifications) {
        this.selectionRepository = selectionRepository;
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.miseEnStageRepository = miseEnStageRepository;
        this.chaineRecrutement = chaineRecrutement;
        this.notifications = notifications;
    }

    public MettreEnStageResponse executer(MettreEnStageRequest request) {

        // 1. La sélection doit exister et être confirmée après entretien.
        Selection selection = selectionRepository.trouverParId(request.getIdSelection())
                .orElseThrow(() -> new SelectionIntrouvableException(request.getIdSelection()));
        if (selection.getStatutSelection() != StatutCandidature.SELECTIONNEE) {
            throw new CandidatureNonSelectionneeException(
                    selection.getIdSelection(),
                    selection.getStatutSelection().name());
        }

        // 2. Résoudre l'entreprise propriétaire et le diplômé concerné.
        String entrepriseProprietaire = chaineRecrutement
                .entrepriseDeLaSelection(selection.getIdSelection())
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer l'entreprise de la sélection "
                                + selection.getIdSelection() + " (chaîne métier incomplète)."));
        String idDiplome = chaineRecrutement
                .diplomeDeLaSelection(selection.getIdSelection())
                .orElseThrow(() -> new IllegalStateException(
                        "Impossible de déterminer le diplômé de la sélection "
                                + selection.getIdSelection() + " (chaîne métier incomplète)."));

        // 3. Une seule mise en stage active par diplômé (RG-44, RG-48).
        if (miseEnStageRepository.existeParSelection(selection.getIdSelection())) {
            throw new MiseEnStageDejaExistanteException(selection.getIdSelection());
        }
        if (miseEnStageRepository.trouverStageActifParDiplome(idDiplome).isPresent()) {
            throw new DiplomeDejaEnStageException(idDiplome);
        }

        // 4. Une période de stage dure au maximum trois mois (RG-46).
        validerDates(request.getDateDebut(), request.getDateFinStage());

        // 5. Création de la mise en stage.
        MiseEnStage miseEnStage = new MiseEnStage(
                miseEnStageRepository.prochainId(),
                request.getDateDebut(),
                request.getDateFinStage(),
                StatutStage.EN_COURS,
                selection.getIdSelection(),
                entrepriseProprietaire
        );
        miseEnStageRepository.sauvegarder(miseEnStage);

        // 6. La candidature retenue passe à VALIDEE.
        Preselection preselection = preselectionRepository
                .trouverParId(selection.getIdPreselection())
                .orElseThrow(() -> new PreselectionIntrouvableException(
                        selection.getIdPreselection()));
        Candidature candidature = candidatureRepository
                .trouverParId(preselection.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        preselection.getIdCandidature()));
        candidature.changerStatut(StatutCandidature.VALIDEE);
        candidatureRepository.sauvegarder(candidature);

        // 7. Les autres pistes du diplômé deviennent caduques (RG-44).
        rendreCaduquesLesAutresPistes(idDiplome, candidature.getIdCandidature());

        // 8. Le diplômé est notifié de sa mise en stage (RG-45).
        notifications.notifierCandidatDeSelection(
                selection.getIdSelection(),
                NotificationsRecrutement.MISE_EN_STAGE,
                "Votre mise en stage a été décidée par FONEA à compter du "
                        + request.getDateDebut() + ".");

        return new MettreEnStageResponse(
                miseEnStage.getIdMiseStage(),
                miseEnStage.getDateDebut(),
                miseEnStage.getDateFin(),
                miseEnStage.getStatutStage(),
                miseEnStage.getIdSelection()
        );
    }

    private void rendreCaduquesLesAutresPistes(String idDiplome,
                                               String idCandidatureRetenue) {
        for (Candidature autre : candidatureRepository.candidaturesParDiplome(idDiplome)) {
            if (idCandidatureRetenue.equals(autre.getIdCandidature())) {
                continue;
            }
            StatutCandidature statut = autre.getStatutCandidature();
            if (statut != StatutCandidature.PRESELECTIONNEE
                    && statut != StatutCandidature.SELECTIONNEE) {
                continue;
            }
            for (Preselection preselection : preselectionRepository
                    .trouverParCandidature(autre.getIdCandidature())) {
                caduquerPreselectionEtSelections(preselection);
            }
            autre.marquerCaduqueParMiseEnStage(MOTIF_CADUCITE);
            candidatureRepository.sauvegarder(autre);
        }
    }

    private void caduquerPreselectionEtSelections(Preselection preselection) {
        StatutCandidature statut = preselection.getStatutPreselection();
        if (statut != StatutCandidature.PRESELECTIONNEE
                && statut != StatutCandidature.SELECTIONNEE) {
            return;
        }
        preselection.marquerCaduque();
        preselectionRepository.sauvegarder(preselection);
        for (Selection selection : selectionRepository
                .trouverParPreselection(preselection.getIdPreselection())) {
            if (selection.getStatutSelection() == StatutCandidature.EN_ATTENTE
                    || selection.getStatutSelection() == StatutCandidature.SELECTIONNEE) {
                selection.marquerCaduque(MOTIF_CADUCITE);
                selectionRepository.sauvegarder(selection);
            }
        }
    }

    private static void validerDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new DatesStageInvalidesException(
                    "Les dates de début et de fin sont obligatoires.");
        }
        if (fin.isBefore(debut)) {
            throw new DatesStageInvalidesException(
                    "La date de fin doit être postérieure ou égale à la date de début.");
        }
        if (fin.isAfter(debut.plusMonths(MiseEnStage.DUREE_MAX_MOIS))) {
            throw new DureeStageDepasseeException(
                    "Une période de stage ne peut pas dépasser "
                            + MiseEnStage.DUREE_MAX_MOIS + " mois.");
        }
    }
}




