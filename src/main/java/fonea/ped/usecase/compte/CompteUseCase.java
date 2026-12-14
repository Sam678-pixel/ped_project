package fonea.ped.usecase.compte;

import fonea.ped.entity.securite.Compte;import java.time.LocalDateTime;import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cas d'usage et orchestration liÃ©s aux comptes (module Compte).
 */
@Service
@Transactional
public class CompteUseCase {

    private final CompteRepository compteRepository;

    public CompteUseCase(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    public Compte creer(Compte compte) {
        return compteRepository.sauvegarder(compte);
    }

    public Compte modifier(Compte compte) {
        return compteRepository.sauvegarder(compte);
    }

    public void supprimer(String idCompte) {
        compteRepository.supprimer(idCompte);
    }    public List<SessionActive> consulterSessionsActives(String idCompte) {        return compteRepository.consulterSessionsActives(idCompte);    }    public boolean revoquerSessionUtilisateur(String idCompte, String idSession) {        return compteRepository.revoquerSessionUtilisateur(idCompte, idSession);    }    public int revoquerToutesSessions(String idCompte) {        return compteRepository.revoquerToutesSessions(idCompte);    }    public List<TentativeConnexion> consulterTentativesConnexion(String idCompte) {        return compteRepository.consulterTentativesConnexion(idCompte);    }    public List<TentativeConnexion> consulterConnexionsSuspectes() {        return compteRepository.consulterConnexionsSuspectes();    }    public void verrouillerCompte(String idCompte, LocalDateTime verrouilleJusqua, String motif) {        compteRepository.verrouillerCompte(idCompte, verrouilleJusqua, motif);    }    public void enregistrerSession(SessionActive session) {        compteRepository.enregistrerSession(session);    }    public boolean sessionActive(String idSession) {        return compteRepository.sessionActive(idSession);    }    public void enregistrerTentative(String identifiant, boolean reussie, String adresseIp, String motif) {        compteRepository.enregistrerTentative(identifiant, reussie, adresseIp, motif);    }    public boolean compteVerrouille(String idUtilisateur) {        return compteRepository.compteVerrouille(idUtilisateur);    }
}
