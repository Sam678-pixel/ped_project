package fonea.ped.usecase.entreprise;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fonea.ped.entity.entreprise.Entreprise;
import fonea.ped.entity.entreprise.EntrepriseSecteur;
import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.usecase.entreprise.EntrepriseRepository;
import fonea.ped.usecase.parametres.SecteurRepository;

/**
 * Cas d'usage « créer une entreprise » (et la rattacher à ses secteurs).
 *
 * <p>Le {@code SecteurRepository} était injecté mais jamais utilisé, et les
 * liaisons {@code appartient_a} n'étaient jamais écrites.</p>
 */
@Service
@Transactional
public class CreerEntrepriseUseCase {

    private final EntrepriseRepository entrepriseRepository;
    private final SecteurRepository secteurRepository;

    public CreerEntrepriseUseCase(EntrepriseRepository entrepriseRepository,
                                  SecteurRepository secteurRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.secteurRepository = secteurRepository;
    }

    public CreerEntrepriseResponse executer(CreerEntrepriseRequest request) {

        if (request.getRaisonSocial() == null || request.getRaisonSocial().isBlank()) {
            throw new IllegalArgumentException("La raison sociale est obligatoire.");
        }

        List<String> idsSecteurs = request.getIdsSecteurs();
        if (idsSecteurs != null) {
            for (String idSecteur : idsSecteurs) {
                if (idSecteur == null || !secteurRepository.existeParId(idSecteur)) {
                    throw new ReferenceIntrouvableException("Secteur", idSecteur);
                }
            }
        }

        String nouvelId = entrepriseRepository.prochainId();
        Entreprise entreprise = new Entreprise(
                nouvelId,
                request.getRaisonSocial(),
                request.getAdresse(),
                request.getNiu(),
                request.getIdUtilisateur()
        );
        entrepriseRepository.sauvegarder(entreprise);

        if (idsSecteurs != null) {
            for (String idSecteur : idsSecteurs) {
                entrepriseRepository.sauvegarder(
                        new EntrepriseSecteur(entreprise.getIdEntreprise(), idSecteur));
            }
        }

        return new CreerEntrepriseResponse(
                entreprise.getIdEntreprise(),
                entreprise.getRaisonSociale(),
                entreprise.getAdresse(),
                entreprise.getNiu(),
                entreprise.getIdUtilisateur()
        );
    }
}


