package fonea.ped.interfaceAdapter.gateways;

import fonea.ped.entity.entreprise.Entreprise;
import fonea.ped.entity.entreprise.EntrepriseSecteur;
import fonea.ped.infrastructure.persistence.repositories.JdbcEntrepriseRepository;
import fonea.ped.usecase.entreprise.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

public class EntrepriseGateway implements EntrepriseRepository {

    private final EntrepriseRepository delegate;

    public EntrepriseGateway() { this(new JdbcEntrepriseRepository()); }
    public EntrepriseGateway(EntrepriseRepository d) { this.delegate = d; }

    @Override public Entreprise sauvegarder(Entreprise e) { return delegate.sauvegarder(e); }
    @Override public Optional<Entreprise> trouverParId(String id) { return delegate.trouverParId(id); }
    @Override public List<Entreprise> trouverToutes() { return delegate.trouverToutes(); }
    @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
    @Override public String prochainId() { return delegate.prochainId(); }

    @Override public EntrepriseSecteur sauvegarder(EntrepriseSecteur l) { return delegate.sauvegarder(l); }
    @Override public List<EntrepriseSecteur> trouverParEntreprise(String id) { return delegate.trouverParEntreprise(id); }
    @Override public List<EntrepriseSecteur> trouverParSecteur(String id) { return delegate.trouverParSecteur(id); }
    @Override public boolean existe(String idEntreprise, String idSecteur) {
        return delegate.existe(idEntreprise, idSecteur);
    }
    @Override public void supprimer(String idEntreprise, String idSecteur) {
        delegate.supprimer(idEntreprise, idSecteur);
    }
}


