package fonea.ped.interfaceAdapters.gateways;

import fonea.ped.domain.Offres.OffreImage;
import fonea.ped.domain.Offres.OffresStages;
import fonea.ped.domain.Offres.Publication;
import fonea.ped.useCase.useCaseOffres.ports.OffreImageRepository;
import fonea.ped.useCase.useCaseOffres.ports.OffreRepository;
import fonea.ped.useCase.useCaseOffres.ports.PublicationRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcOffreImageRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcOffreRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcPublicationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class OffreGateways {

    private OffreGateways() {}

    public static class OffreGateway implements OffreRepository {
        private final OffreRepository delegate;
        public OffreGateway() { this(new JdbcOffreRepository()); }
        public OffreGateway(OffreRepository d) { this.delegate = d; }
        @Override public OffresStages sauvegarder(OffresStages o) { return delegate.sauvegarder(o); }
        @Override public OffresStages mettreAJour(OffresStages o, int versionAttendue) {
            return delegate.mettreAJour(o, versionAttendue);
        }
        @Override public Optional<OffresStages> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<OffresStages> trouverToutes() { return delegate.trouverToutes(); }
        @Override public List<OffresStages> trouverParConvention(String id) { return delegate.trouverParConvention(id); }
        @Override public List<OffresStages> trouverACloturer(LocalDate date) { return delegate.trouverACloturer(date); }
        @Override public List<OffresStages> offrePubliees() { return delegate.offrePubliees(); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }
    }

    public static class OffreImageGateway implements OffreImageRepository {
        private final OffreImageRepository delegate;
        public OffreImageGateway() { this(new JdbcOffreImageRepository()); }
        public OffreImageGateway(OffreImageRepository d) { this.delegate = d; }
        @Override public OffreImage sauvegarder(OffreImage image) { return delegate.sauvegarder(image); }
        @Override public Optional<OffreImage> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<OffreImage> trouverParOffre(String id) { return delegate.trouverParOffre(id); }
        @Override public int compterParOffre(String id) { return delegate.compterParOffre(id); }
        @Override public void mettreAJourOrdre(String id, int ordre) { delegate.mettreAJourOrdre(id, ordre); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public void supprimerParOffre(String id) { delegate.supprimerParOffre(id); }
        @Override public String prochainId() { return delegate.prochainId(); }
    }

    public static class PublicationGateway implements PublicationRepository {
        private final PublicationRepository delegate;
        public PublicationGateway() { this(new JdbcPublicationRepository()); }
        public PublicationGateway(PublicationRepository d) { this.delegate = d; }
        @Override public Publication sauvegarder(Publication p) { return delegate.sauvegarder(p); }
        @Override public Optional<Publication> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Publication> trouverParOffre(String id) { return delegate.trouverParOffre(id); }
        @Override public Optional<Publication> trouverActiveParOffre(String id) { return delegate.trouverActiveParOffre(id); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }
        @Override public List<Publication> trouverToutes() { return delegate.trouverToutes();}
    }
}
