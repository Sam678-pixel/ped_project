package fonea.ped.infrastructure.securite;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import fonea.ped.entity.recrutement.LotPreselection;
import fonea.ped.usecase.preselection.PreselectionRepository;

/**
 * Portée de lecture d'un agent de présélection (RG-31, RG-55).
 *
 * <p>La matrice ped1.md précise « Agent : son lot » pour
 * {@code CANDIDATURE_CONSULTER_DOSSIER} et {@code PRESELECTION_FAIRE} : un
 * agent ne voit que les candidatures et présélections rattachées aux lots qui
 * lui sont affectés. Le responsable de présélection, qui détient en plus
 * {@code PRESELECTION_REPARTIR} ou {@code PRESELECTION_VALIDER}, conserve la
 * vision globale de son périmètre.</p>
 */
@Component
public class PorteePreselection {

    private final UtilisateurCourant utilisateurCourant;
    private final AgentFoneaCourant agentFoneaCourant;
    private final PreselectionRepository preselectionRepository;

    public PorteePreselection(UtilisateurCourant utilisateurCourant,
                              AgentFoneaCourant agentFoneaCourant,
                              PreselectionRepository preselectionRepository) {
        this.utilisateurCourant = utilisateurCourant;
        this.agentFoneaCourant = agentFoneaCourant;
        this.preselectionRepository = preselectionRepository;
    }

    /**
     * Vrai pour un agent de présélection stricto sensu : il peut traiter son
     * lot mais ne répartit ni ne valide les lots des autres.
     */
    public boolean estAgentDePreselection() {
        return utilisateurCourant.possede("PRESELECTION_FAIRE")
                && !utilisateurCourant.possede("PRESELECTION_REPARTIR")
                && !utilisateurCourant.possede("PRESELECTION_VALIDER");
    }

    /** Lots affectés à l'agent connecté, ou liste vide s'il n'est pas agent. */
    public List<LotPreselection> mesLots() {
        if (!estAgentDePreselection()) {
            return List.of();
        }
        return preselectionRepository.trouverLotsParAgent(
                agentFoneaCourant.idObligatoire());
    }

    /** Identifiants des lots affectés à l'agent connecté. */
    public Set<String> idLotsAutorises() {
        return mesLots().stream()
                .map(LotPreselection::getIdLot)
                .collect(Collectors.toSet());
    }

    /** Candidatures rattachées aux lots affectés à l'agent connecté. */
    public Set<String> idCandidaturesAutorisees() {
        return mesLots().stream()
                .flatMap(lot -> lot.getIdCandidatures().stream())
                .collect(Collectors.toSet());
    }
}


