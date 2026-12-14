package fonea.ped.interfaceAdapter.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.infrastructure.securite.UtilisateurCourant;
import fonea.ped.interfaceAdapter.controller.ApiDtos;
import fonea.ped.usecase.diplome.CreerDiplomeRequest;
import fonea.ped.usecase.diplome.CreerDiplomeResponse;
import fonea.ped.usecase.diplome.CreerDiplomeUseCase;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * API de crÃ©ation des profils diplÃ´mÃ©s.
 *
 * <p>Le profil est toujours rattachÃ© Ã  un compte {@code Utilisateur} existant :
 * sans ce contrÃ´le, la clÃ© Ã©trangÃ¨re Ã©chouait en 500 au lieu d'un 404 lisible.</p>
 */
@RestController
@RequestMapping("/api/diplomes")
public class DiplomeController {

    private final CreerDiplomeUseCase creerDiplomeUseCase;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurCourant utilisateurCourant;

    public DiplomeController(CreerDiplomeUseCase creerDiplomeUseCase,
                             UtilisateurRepository utilisateurRepository,
                             UtilisateurCourant utilisateurCourant) {
        this.creerDiplomeUseCase = creerDiplomeUseCase;
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurCourant = utilisateurCourant;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_CREER')")
    public CreerDiplomeResponse creer(@RequestBody ApiDtos.CreerDiplome corps) {
        String idUtilisateur = corps.idUtilisateur() != null && !corps.idUtilisateur().isBlank()
                ? corps.idUtilisateur()
                : utilisateurCourant.id();

        // Un compte diplÃ´mÃ© ne crÃ©e que son propre profil.
        if (utilisateurCourant.aRole("DIPLOME")
                && !utilisateurCourant.estAdmin()
                && !idUtilisateur.equals(utilisateurCourant.id())) {
            throw new AccessDeniedException(
                    "Un diplÃ´mÃ© ne peut crÃ©er que son propre profil.");
        }

        if (!utilisateurRepository.existeParId(idUtilisateur)) {
            throw new ReferenceIntrouvableException("Utilisateur", idUtilisateur);
        }

        CreerDiplomeRequest requete = new CreerDiplomeRequest(
                corps.nom(),
                corps.prenom(),
                corps.dateNaissance(),
                corps.sexe(),
                corps.niveauDiplome(),
                corps.anneeObtention(),
                corps.filiere(),
                idUtilisateur);

        return creerDiplomeUseCase.executer(requete);
    }
}



