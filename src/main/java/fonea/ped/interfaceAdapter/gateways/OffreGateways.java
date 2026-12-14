package fonea.ped.interfaceAdapter.gateways;

import fonea.ped.entity.Offres.OffreCompetence;
import fonea.ped.entity.Offres.OffreCritere;
import fonea.ped.entity.Offres.OffreImage;
import fonea.ped.entity.Offres.OffrePrerequis;
import fonea.ped.entity.Offres.OffreQualification;
import fonea.ped.entity.Offres.OffresStages;
import fonea.ped.entity.Offres.Publication;
import fonea.ped.usecase.offres.OffreRepository;
import fonea.ped.usecase.offres.PublicationRepository;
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

        @Override public OffreImage sauvegarder(OffreImage image) { return delegate.sauvegarder(image); }
        @Override public Optional<OffreImage> trouverImageParId(String id) { return delegate.trouverImageParId(id); }
        @Override public List<OffreImage> trouverImagesParOffre(String id) { return delegate.trouverImagesParOffre(id); }
        @Override public int compterImagesParOffre(String id) { return delegate.compterImagesParOffre(id); }
        @Override public void mettreAJourOrdreImage(String id, int ordre) { delegate.mettreAJourOrdreImage(id, ordre); }
        @Override public void supprimerImage(String id) { delegate.supprimerImage(id); }
        @Override public void supprimerImagesParOffre(String id) { delegate.supprimerImagesParOffre(id); }
        @Override public String prochainIdImage() { return delegate.prochainIdImage(); }

        @Override public OffreCompetence sauvegarder(OffreCompetence l) { return delegate.sauvegarder(l); }
        @Override public List<OffreCompetence> trouverCompetencesParOffre(String id) {
            return delegate.trouverCompetencesParOffre(id);
        }
        @Override public void supprimerCompetencesParOffre(String id) { delegate.supprimerCompetencesParOffre(id); }
        @Override public String prochainIdCompetence() { return delegate.prochainIdCompetence(); }

        @Override public OffreCritere sauvegarder(OffreCritere l) { return delegate.sauvegarder(l); }
        @Override public List<OffreCritere> trouverCriteresParOffre(String id) {
            return delegate.trouverCriteresParOffre(id);
        }
        @Override public List<OffreCritere> trouverCriteresParCritere(String id) {
            return delegate.trouverCriteresParCritere(id);
        }
        @Override public void supprimerCriteresParOffre(String id) { delegate.supprimerCriteresParOffre(id); }
        @Override public String prochainIdCritere() { return delegate.prochainIdCritere(); }

        @Override public OffrePrerequis sauvegarder(OffrePrerequis l) { return delegate.sauvegarder(l); }
        @Override public List<OffrePrerequis> trouverPrerequisParOffre(String id) {
            return delegate.trouverPrerequisParOffre(id);
        }
        @Override public void supprimerPrerequisParOffre(String id) { delegate.supprimerPrerequisParOffre(id); }
        @Override public String prochainIdPrerequis() { return delegate.prochainIdPrerequis(); }

        @Override public OffreQualification sauvegarder(OffreQualification l) { return delegate.sauvegarder(l); }
        @Override public List<OffreQualification> trouverQualificationsParOffre(String id) {
            return delegate.trouverQualificationsParOffre(id);
        }
        @Override public void supprimerQualificationsParOffre(String id) {
            delegate.supprimerQualificationsParOffre(id);
        }
        @Override public String prochainIdQualification() { return delegate.prochainIdQualification(); }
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


