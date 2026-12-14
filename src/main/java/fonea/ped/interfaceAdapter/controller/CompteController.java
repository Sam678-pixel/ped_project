package fonea.ped.interfaceAdapter.controller;

import fonea.ped.usecase.compte.CompteUseCase;
import fonea.ped.usecase.compte.SessionActive;
import fonea.ped.usecase.compte.TentativeConnexion;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Routes d'administration des sessions et tentatives d'authentification. */
@RestController
@RequestMapping("/api/comptes")
@PreAuthorize("hasAuthority('PERM_UTILISATEUR_ATTRIBUER_PROFIL')")
public class CompteController {

    private final CompteUseCase compteUseCase;

    public CompteController(CompteUseCase compteUseCase) {
        this.compteUseCase = compteUseCase;
    }

    @GetMapping("/utilisateurs/{idUtilisateur}/sessions")
    public List<SessionActive> consulterSessionsActives(@PathVariable String idUtilisateur) {
        return compteUseCase.consulterSessionsActives(idUtilisateur);
    }

    @DeleteMapping("/utilisateurs/{idUtilisateur}/sessions/{idSession}")
    public ResponseEntity<Void> revoquerSession(@PathVariable String idUtilisateur,
                                                @PathVariable String idSession) {
        return compteUseCase.revoquerSessionUtilisateur(idUtilisateur, idSession)
                ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/utilisateurs/{idUtilisateur}/sessions")
    public int revoquerToutesSessions(@PathVariable String idUtilisateur) {
        return compteUseCase.revoquerToutesSessions(idUtilisateur);
    }

    @GetMapping("/utilisateurs/{idUtilisateur}/tentatives-connexion")
    public List<TentativeConnexion> consulterTentativesConnexion(@PathVariable String idUtilisateur) {
        return compteUseCase.consulterTentativesConnexion(idUtilisateur);
    }

    @GetMapping("/connexions-suspectes")
    public List<TentativeConnexion> consulterConnexionsSuspectes() {
        return compteUseCase.consulterConnexionsSuspectes();
    }

    @PostMapping("/utilisateurs/{idUtilisateur}/verrouiller")
    public ResponseEntity<Void> verrouillerCompte(@PathVariable String idUtilisateur,
                                                  @RequestBody VerrouillerCompte demande) {
        compteUseCase.verrouillerCompte(idUtilisateur, demande.verrouilleJusqua(), demande.motif());
        return ResponseEntity.noContent().build();
    }

    public record VerrouillerCompte(LocalDateTime verrouilleJusqua, String motif) {
    }
}
