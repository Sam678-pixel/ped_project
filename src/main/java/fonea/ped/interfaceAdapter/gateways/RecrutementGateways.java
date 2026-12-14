package fonea.ped.interfaceAdapter.gateways;

import fonea.ped.entity.Offres.PreselectionCritere;
import fonea.ped.entity.recrutement.*;
import fonea.ped.infrastructure.persistence.repositories.*;
import fonea.ped.usecase.candidature.CandidatureRepository;
import fonea.ped.usecase.entretien.EntretienRepository;
import fonea.ped.usecase.preselection.PreselectionRepository;
import fonea.ped.usecase.selection.SelectionRepository;

import java.util.List;
import java.util.Optional;

public final class RecrutementGateways {

    private RecrutementGateways() {}

    public static class CandidatureGateway implements CandidatureRepository {
        private final CandidatureRepository delegate;
        public CandidatureGateway() { this(new JdbcCandidatureRepository()); }
        public CandidatureGateway(CandidatureRepository d) { this.delegate = d; }
        @Override public Candidature sauvegarder(Candidature c) { return delegate.sauvegarder(c); }
        @Override public Optional<Candidature> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Candidature> trouverToutes() { return delegate.trouverToutes(); }
        @Override public long compterToutes() { return delegate.compterToutes(); }
        @Override public List<Candidature> trouverParPublication(String id) { return delegate.trouverParPublication(id); }
        @Override public List<Candidature> candidaturesParDiplome(String id) { return delegate.candidaturesParDiplome(id); }
        @Override public List<Candidature> trouverParOffre(String id) { return delegate.trouverParOffre(id); }
        @Override public boolean existeParDiplomeEtPublication(String d, String p) { return delegate.existeParDiplomeEtPublication(d, p); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }

        @Override public CandidatureDocument sauvegarder(CandidatureDocument l) { return delegate.sauvegarder(l); }
        @Override public List<CandidatureDocument> trouverDocumentsParCandidature(String id) {
            return delegate.trouverDocumentsParCandidature(id);
        }
        @Override public List<CandidatureDocument> trouverCandidaturesParDocument(String id) {
            return delegate.trouverCandidaturesParDocument(id);
        }
        @Override public boolean existeDocumentCandidature(String idCandidature, String idDocument) {
            return delegate.existeDocumentCandidature(idCandidature, idDocument);
        }
        @Override public void supprimerDocumentCandidature(String idCandidature, String idDocument) {
            delegate.supprimerDocumentCandidature(idCandidature, idDocument);
        }

        @Override public Document sauvegarder(Document d) { return delegate.sauvegarder(d); }
        @Override public Optional<Document> trouverDocumentParId(String id) { return delegate.trouverDocumentParId(id); }
        @Override public List<Document> trouverDocumentsParDiplome(String id) { return delegate.trouverDocumentsParDiplome(id); }
        @Override public List<Document> trouverDocumentsParType(String id) { return delegate.trouverDocumentsParType(id); }
        @Override public boolean existeDocumentParId(String id) { return delegate.existeDocumentParId(id); }
        @Override public int remplacerPrefixeChemin(String ancien, String nouveau) {
            return delegate.remplacerPrefixeChemin(ancien, nouveau);
        }
        @Override public void supprimerDocument(String id) { delegate.supprimerDocument(id); }
        @Override public String prochainIdDocument() { return delegate.prochainIdDocument(); }
    }

    public static class PreselectionGateway implements PreselectionRepository {
        private final PreselectionRepository delegate;
        public PreselectionGateway() { this(new JdbcPreselectionRepository()); }
        public PreselectionGateway(PreselectionRepository d) { this.delegate = d; }
        @Override public Preselection sauvegarder(Preselection p) { return delegate.sauvegarder(p); }
        @Override public Optional<Preselection> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Preselection> trouverToutes() { return delegate.trouverToutes(); }
        @Override public List<Preselection> trouverParCandidature(String id) { return delegate.trouverParCandidature(id); }
        @Override public List<Preselection> trouverParOffre(String id) { return delegate.trouverParOffre(id); }
        @Override public List<Preselection> trouverPerimees(java.time.LocalDate date) { return delegate.trouverPerimees(date); }
        @Override public List<Preselection> trouverParAgent(String id) { return delegate.trouverParAgent(id); }
        @Override public boolean existeParCandidature(String id) { return delegate.existeParCandidature(id); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }

        @Override public LotPreselection sauvegarder(LotPreselection l) { return delegate.sauvegarder(l); }
        @Override public Optional<LotPreselection> trouverLotParId(String id) { return delegate.trouverLotParId(id); }
        @Override public List<LotPreselection> trouverTousLots() { return delegate.trouverTousLots(); }
        @Override public List<LotPreselection> trouverLotsParOffre(String id) { return delegate.trouverLotsParOffre(id); }
        @Override public List<LotPreselection> trouverLotsParAgent(String id) { return delegate.trouverLotsParAgent(id); }
        @Override public Optional<LotPreselection> trouverLotParCandidature(String id) { return delegate.trouverLotParCandidature(id); }
        @Override public void supprimerLotsParOffre(String id) { delegate.supprimerLotsParOffre(id); }
        @Override public String prochainIdLot() { return delegate.prochainIdLot(); }

        @Override public PreselectionCritere sauvegarder(PreselectionCritere l) { return delegate.sauvegarder(l); }
        @Override public List<PreselectionCritere> trouverCriteresParPreselection(String id) { return delegate.trouverCriteresParPreselection(id); }
        @Override public List<PreselectionCritere> trouverLiaisonsParCritere(String id) { return delegate.trouverLiaisonsParCritere(id); }
        @Override public boolean existeLiaisonCritere(String idPreselection, String idCritere) { return delegate.existeLiaisonCritere(idPreselection, idCritere); }
        @Override public void supprimerLiaisonCritere(String idPreselection, String idCritere) { delegate.supprimerLiaisonCritere(idPreselection, idCritere); }
    }

    public static class SelectionGateway implements SelectionRepository {
        private final SelectionRepository delegate;
        public SelectionGateway() { this(new JdbcSelectionRepository()); }
        public SelectionGateway(SelectionRepository d) { this.delegate = d; }
        @Override public Selection sauvegarder(Selection s) { return delegate.sauvegarder(s); }
        @Override public Optional<Selection> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Selection> trouverToutes() { return delegate.trouverToutes(); }
        @Override public List<Selection> trouverParPreselection(String id) { return delegate.trouverParPreselection(id); }
        @Override public boolean existeParPreselection(String id) { return delegate.existeParPreselection(id); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }
    }

    public static class EntretienGateway implements EntretienRepository {
        private final EntretienRepository delegate;
        public EntretienGateway() { this(new JdbcEntretienRepository()); }
        public EntretienGateway(EntretienRepository d) { this.delegate = d; }
        @Override public Entretien sauvegarder(Entretien e) { return delegate.sauvegarder(e); }
        @Override public Optional<Entretien> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<Entretien> trouverParSelection(String id) { return delegate.trouverParSelection(id); }
        @Override public List<Entretien> trouverTous() { return delegate.trouverTous(); }
        @Override public String prochainId() { return delegate.prochainId(); }
    }
}



