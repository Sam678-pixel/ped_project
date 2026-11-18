package fonea.ped.useCase.useCaseRecrutement.useCase.retirerCandidature;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.domain.exceptions.CandidatureIntrouvableException;
import fonea.ped.domain.recrutement.Candidature;
import fonea.ped.useCase.useCaseRecrutement.ports.CandidatureRepository;

/**
 * Retrait par le diplômé (RG-26). Le statut devient {@code DESISTEE} et la
 * phase concernée, l'auteur, la date et le motif sont enregistrés (RG-29).
 */
@Service
@Transactional
public class RetirerCandidatureUseCase {

    private final CandidatureRepository candidatureRepository;

    public RetirerCandidatureUseCase(CandidatureRepository candidatureRepository) {
        this.candidatureRepository = candidatureRepository;
    }

    public Candidature executer(RetirerCandidatureRequest request) {
        Candidature candidature = candidatureRepository
                .trouverParId(request.getIdCandidature())
                .orElseThrow(() -> new CandidatureIntrouvableException(
                        request.getIdCandidature()));

        candidature.retirer(request.getIdDiplome(), LocalDateTime.now(), request.getMotif());
        return candidatureRepository.sauvegarder(candidature);
    }
}
