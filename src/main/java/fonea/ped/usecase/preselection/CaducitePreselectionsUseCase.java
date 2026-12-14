package fonea.ped.usecase.preselection;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.recrutement.Candidature;
import fonea.ped.entity.recrutement.Preselection;
import fonea.ped.entity.recrutement.StatutCandidature;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.notification.NotificationsRecrutement;

/**
 * Caducité automatique des présélections arrivées au terme des trois mois
 * (RG-37, RG-38).
 *
 * <p>Seules les candidatures encore {@code PRESELECTIONNEE} sont concernées :
 * une candidature déjà sélectionnée ou mise en stage poursuit son parcours.
 * Le diplômé est notifié de la caducité (RG-57).</p>
 */
@Service
@Transactional
public class CaducitePreselectionsUseCase {

    public static final String MOTIF_CADUCITE =
            "Présélection expirée après trois mois (RG-38).";

    private final PreselectionRepository preselectionRepository;
    private final CandidatureRepository candidatureRepository;
    private final NotificationsRecrutement notifications;

    public CaducitePreselectionsUseCase(PreselectionRepository preselectionRepository,
                                        CandidatureRepository candidatureRepository,
                                        NotificationsRecrutement notifications) {
        this.preselectionRepository = preselectionRepository;
        this.candidatureRepository = candidatureRepository;
        this.notifications = notifications;
    }

    public int executer() {
        return executer(LocalDate.now());
    }

    /** @return le nombre de présélections effectivement rendues caduques. */
    public int executer(LocalDate date) {
        List<Preselection> perimees = preselectionRepository.trouverPerimees(date);
        int caduques = 0;
        for (Preselection preselection : perimees) {
            if (preselection.getStatutPreselection() != StatutCandidature.PRESELECTIONNEE) {
                continue;
            }
            preselection.marquerCaduque();
            preselectionRepository.sauvegarder(preselection);
            caduques++;

            candidatureRepository.trouverParId(preselection.getIdCandidature())
                    .filter(candidature -> candidature.getStatutCandidature()
                            == StatutCandidature.PRESELECTIONNEE)
                    .ifPresent(this::marquerCandidatureCaduque);
        }
        return caduques;
    }

    private void marquerCandidatureCaduque(Candidature candidature) {
        candidature.marquerCaduque(MOTIF_CADUCITE);
        candidatureRepository.sauvegarder(candidature);
        notifications.notifierCandidatDeCandidature(
                candidature.getIdCandidature(),
                NotificationsRecrutement.PRESELECTION_CADUQUE,
                "Votre présélection est arrivée à expiration et devient caduque.");
    }
}



