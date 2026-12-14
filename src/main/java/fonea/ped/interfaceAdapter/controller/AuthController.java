package fonea.ped.interfaceAdapter.controller;

import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.entity.securite.Utilisateur;
import fonea.ped.infrastructure.securite.JwtService;
import fonea.ped.infrastructure.securite.UtilisateurDetailsService;
import fonea.ped.interfaceAdapter.controller.ApiDtos.Jeton;
import fonea.ped.interfaceAdapter.controller.ApiDtos.Login;
import fonea.ped.interfaceAdapter.controller.ApiDtos.UtilisateurConnecte;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;
import fonea.ped.usecase.compte.CompteUseCase;
import fonea.ped.usecase.compte.SessionActive;

/**
 * Point d'entrée d'authentification : échange email + mot de passe contre un
 * jeton JWT, puis permet de consulter l'identité courante.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurDetailsService utilisateurDetailsService;
    private final JwtService jwtService;
    private final CompteUseCase compteUseCase;

    public AuthController(AuthenticationManager authenticationManager,
                          UtilisateurRepository utilisateurRepository,
                          UtilisateurDetailsService utilisateurDetailsService,
                          JwtService jwtService,
                          CompteUseCase compteUseCase) {
        this.authenticationManager = authenticationManager;
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurDetailsService = utilisateurDetailsService;
        this.jwtService = jwtService;
        this.compteUseCase = compteUseCase;
    }

    /**
     * Authentifie un utilisateur et renvoie un jeton porteur.
     *
     * <p>L'identifiant accepté est l'email (ou l'idUtilisateur) ; la réponse
     * contient aussi le rôle afin que le client puisse adapter son affichage.</p>
     */
    @PostMapping("/login")
    public Jeton login(@RequestBody Login demande, HttpServletRequest requete) {
        if (demande == null || demande.email() == null || demande.motDePasse() == null) {
            throw new IllegalArgumentException("L'email et le mot de passe sont obligatoires.");
        }

        String identifiant = demande.email().trim();
        String adresseIp = requete.getRemoteAddr();
        try {
            Utilisateur candidat = utilisateurRepository.trouverParEmail(identifiant)
                    .or(() -> utilisateurRepository.trouverParId(identifiant)).orElse(null);
            if (candidat != null && compteUseCase.compteVerrouille(candidat.getIdUtilisateur())) {
                throw new LockedException("Compte temporairement verrouillé.");
            }
            Authentication authentification = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifiant, demande.motDePasse()));

            Utilisateur utilisateur = utilisateurRepository
                    .trouverParId(authentification.getName())
                    .orElseThrow(() -> new ReferenceIntrouvableException(
                            "Utilisateur", authentification.getName()));

            String codeRole = utilisateurDetailsService.codeRole(utilisateur);
            String idSession = UUID.randomUUID().toString();
            LocalDateTime ouverture = LocalDateTime.now();
            LocalDateTime expiration = ouverture.plusSeconds(jwtService.getExpirationSecondes());
            String jeton = jwtService.generer(
                    utilisateur.getIdUtilisateur(), utilisateur.getEmail(), codeRole, idSession);
            compteUseCase.enregistrerSession(new SessionActive(idSession, utilisateur.getIdUtilisateur(),
                    ouverture, expiration, adresseIp, requete.getHeader("User-Agent")));
            compteUseCase.enregistrerTentative(identifiant, true, adresseIp, null);

            return new Jeton(jeton, "Bearer", jwtService.getExpirationSecondes(), idSession,
                    utilisateur.getIdUtilisateur(), utilisateur.getEmail(), codeRole);
        } catch (AuthenticationException exception) {
            compteUseCase.enregistrerTentative(identifiant, false, adresseIp, "IDENTIFIANTS_INVALIDES");
            throw exception;
        }
    }

    /** Identité et autorités de l'appelant authentifié. */
    @GetMapping("/moi")
    public UtilisateurConnecte moi(Authentication authentification) {
        Utilisateur utilisateur = utilisateurRepository
                .trouverParId(authentification.getName())
                .orElseThrow(() -> new ReferenceIntrouvableException(
                        "Utilisateur", authentification.getName()));

        List<String> autorites = authentification.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();

        return new UtilisateurConnecte(
                utilisateur.getIdUtilisateur(),
                utilisateur.getEmail(),
                utilisateurDetailsService.codeRole(utilisateur),
                autorites);
    }
}


