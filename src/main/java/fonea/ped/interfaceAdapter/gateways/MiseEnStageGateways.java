package fonea.ped.interfaceAdapter.gateways;

import fonea.ped.entity.MiseEnStage.*;
import fonea.ped.infrastructure.persistence.repositories.*;
import fonea.ped.usecase.miseEnStage.MiseEnStageRepository;

import java.util.List;
import java.util.Optional;

public final class MiseEnStageGateways {

    private MiseEnStageGateways() {}

    public static class MiseEnStageGateway implements MiseEnStageRepository {
        private final MiseEnStageRepository delegate;
        public MiseEnStageGateway() { this(new JdbcMiseEnStageRepository()); }
        public MiseEnStageGateway(MiseEnStageRepository d) { this.delegate = d; }

        @Override public MiseEnStage sauvegarder(MiseEnStage m) { return delegate.sauvegarder(m); }
        @Override public Optional<MiseEnStage> trouverParId(String id) { return delegate.trouverParId(id); }
        @Override public List<MiseEnStage> trouverToutes() { return delegate.trouverToutes(); }
        @Override public long compterStagesEnCours() { return delegate.compterStagesEnCours(); }
        @Override public Optional<MiseEnStage> trouverParSelection(String id) { return delegate.trouverParSelection(id); }
        @Override public List<MiseEnStage> trouverParEntreprise(String id) { return delegate.trouverParEntreprise(id); }
        @Override public List<MiseEnStage> trouverParDiplome(String id) { return delegate.trouverParDiplome(id); }
        @Override public Optional<MiseEnStage> trouverStageActifParDiplome(String id) { return delegate.trouverStageActifParDiplome(id); }
        @Override public boolean existeParId(String id) { return delegate.existeParId(id); }
        @Override public boolean existeParSelection(String id) { return delegate.existeParSelection(id); }
        @Override public void supprimer(String id) { delegate.supprimer(id); }
        @Override public String prochainId() { return delegate.prochainId(); }

        @Override public Decrochage sauvegarder(Decrochage d) { return delegate.sauvegarder(d); }
        @Override public Optional<Decrochage> trouverDecrochageParId(String id) { return delegate.trouverDecrochageParId(id); }
        @Override public List<Decrochage> trouverTousDecrochages() { return delegate.trouverTousDecrochages(); }
        @Override public long compterDecrochages() { return delegate.compterDecrochages(); }
        @Override public Optional<Decrochage> trouverDecrochageParMiseEnStage(String id) { return delegate.trouverDecrochageParMiseEnStage(id); }
        @Override public boolean existeDecrochageParMiseEnStage(String id) { return delegate.existeDecrochageParMiseEnStage(id); }
        @Override public boolean existeDecrochageParId(String id) { return delegate.existeDecrochageParId(id); }
        @Override public void supprimerDecrochage(String id) { delegate.supprimerDecrochage(id); }
        @Override public String prochainIdDecrochage() { return delegate.prochainIdDecrochage(); }

        @Override public Renouvellement sauvegarder(Renouvellement r) { return delegate.sauvegarder(r); }
        @Override public Optional<Renouvellement> trouverRenouvellementParId(String id) { return delegate.trouverRenouvellementParId(id); }
        @Override public List<Renouvellement> trouverTousRenouvellements() { return delegate.trouverTousRenouvellements(); }
        @Override public Optional<Renouvellement> trouverRenouvellementParMiseEnStage(String id) { return delegate.trouverRenouvellementParMiseEnStage(id); }
        @Override public boolean existeRenouvellementParMiseEnStage(String id) { return delegate.existeRenouvellementParMiseEnStage(id); }
        @Override public boolean existeRenouvellementParId(String id) { return delegate.existeRenouvellementParId(id); }
        @Override public void supprimerRenouvellement(String id) { delegate.supprimerRenouvellement(id); }
        @Override public String prochainIdRenouvellement() { return delegate.prochainIdRenouvellement(); }
    }
}



