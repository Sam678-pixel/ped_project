package fonea.ped.interfaceAdapter.gateways;

import fonea.ped.entity.convention.model.Convention;
import fonea.ped.entity.convention.model.Resiliation;
import fonea.ped.entity.convention.model.ResiliationMotif;
import fonea.ped.infrastructure.persistence.repositories.JdbcConventionRepository;
import fonea.ped.usecase.convention.ConventionRepository;

import java.util.List;
import java.util.Optional;

public final class ConventionGateways {

    private ConventionGateways() {}

    public static class ConventionGateway implements ConventionRepository {
        private final ConventionRepository delegate;
        public ConventionGateway() { this(new JdbcConventionRepository()); }
        public ConventionGateway(ConventionRepository d) { this.delegate = d; }
        @Override public Convention sauvegarder(Convention c) { return delegate.sauvegarder(c); }
        @Override public Optional<Convention> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Convention> trouverToutes() { return delegate.trouverToutes(); }
        @Override public List<Convention> trouverParEntreprise(String id) { return delegate.trouverParEntreprise(id); }
        @Override public List<Convention> trouverActives() { return delegate.trouverActives(); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }

        @Override public Resiliation sauvegarder(Resiliation r) { return delegate.sauvegarder(r); }
        @Override public Optional<Resiliation> trouverResiliationParId(String id) {
            return delegate.trouverResiliationParId(id);
        }
        @Override public List<Resiliation> trouverResiliationsParConvention(String id) {
            return delegate.trouverResiliationsParConvention(id);
        }
        @Override public List<Resiliation> trouverToutesResiliations() {
            return delegate.trouverToutesResiliations();
        }
        @Override public boolean existeResiliationParId(String id) { return delegate.existeResiliationParId(id); }
        @Override public void supprimerResiliation(String id) { delegate.supprimerResiliation(id); }
        @Override public String prochainIdResiliation() { return delegate.prochainIdResiliation(); }

        @Override public ResiliationMotif sauvegarder(ResiliationMotif l) { return delegate.sauvegarder(l); }
        @Override public List<ResiliationMotif> trouverMotifsParResiliation(String id) {
            return delegate.trouverMotifsParResiliation(id);
        }
        @Override public List<ResiliationMotif> trouverResiliationsParMotif(String id) {
            return delegate.trouverResiliationsParMotif(id);
        }
        @Override public boolean existeResiliationMotif(String idResiliation, String idMotif) {
            return delegate.existeResiliationMotif(idResiliation, idMotif);
        }
        @Override public void supprimerResiliationMotif(String idResiliation, String idMotif) {
            delegate.supprimerResiliationMotif(idResiliation, idMotif);
        }
    }
}


