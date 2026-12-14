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
import fonea.ped.usecase.entreprise.CreerEntrepriseRequest;
import fonea.ped.usecase.entreprise.CreerEntrepriseResponse;
import fonea.ped.usecase.entreprise.CreerEntrepriseUseCase;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * API de crÃ©ation des entreprises (et de leur rattachement aux secteurs).
 */
@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseController {

    private final CreerEntrepriseUseCase creerEntrepriseUseCase;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurCourant utilisateurCourant;

    public EntrepriseController(CreerEntrepriseUseCase creerEntrepriseUseCase,
                                UtilisateurRepository utilisateurRepository,
                                UtilisateurCourant utilisateurCourant) {
        this.creerEntrepriseUseCase = creerEntrepriseUseCase;
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurCourant = utilisateurCourant;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_CREER')")
    public CreerEntrepriseResponse creer(@RequestBody ApiDtos.CreerEntreprise corps) {
        // La crÃ©ation d'une entreprise est une opÃ©ration d'administration :
        // la matrice ne l'attribue qu'Ã  l'administrateur (RG-54).
        if (!utilisateurCourant.estAdmin()) {
            throw new AccessDeniedException(
                    "Seul l'administrateur peut crÃ©er une entreprise.");
        }
        if (corps.idUtilisateur() == null || corps.idUtilisateur().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du compte utilisateur de l'entreprise est obligatoire.");
        }
        if (!utilisateurRepository.existeParId(corps.idUtilisateur())) {
            throw new ReferenceIntrouvableException("Utilisateur", corps.idUtilisateur());
        }

        CreerEntrepriseRequest requete = new CreerEntrepriseRequest(
                corps.raisonSocial(),
                corps.adresse(),
                corps.niu(),
                corps.idUtilisateur(),
                corps.idsSecteurs());

        return creerEntrepriseUseCase.executer(requete);
    }
}



