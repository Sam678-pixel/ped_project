package fonea.ped.interfaceAdapter.gateways;

import java.util.List;

import fonea.ped.entity.MiseEnStage.DecrochageMotif;
import fonea.ped.entity.Offres.CompetencePoste;
import fonea.ped.entity.Offres.CritereCompetence;
import fonea.ped.entity.Offres.CriterePrerequis;
import fonea.ped.entity.Offres.CritereTechniqueLinguistique;
import fonea.ped.entity.Offres.QualificationCompetence;
import fonea.ped.entity.diplome.DiplomeCompetence;
import fonea.ped.entity.entreprise.EntrepriseSecteur;
import fonea.ped.entity.securite.RolePermission;

import fonea.ped.infrastructure.persistence.repositories.JdbcCompetencePosteRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcCritereCompetenceRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcCriterePrerequisRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcCritereTechniqueLinguistiqueRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcDecrochageMotifRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcQualificationCompetenceRepository;
import fonea.ped.infrastructure.persistence.repositories.JdbcRolePermissionRepository;

import fonea.ped.usecase.miseEnStage.DecrochageMotifRepository;
import fonea.ped.usecase.parametres.CompetencePosteRepository;
import fonea.ped.usecase.parametres.CritereCompetenceRepository;
import fonea.ped.usecase.parametres.CriterePrerequisRepository;
import fonea.ped.usecase.parametres.CritereTechniqueLinguistiqueRepository;
import fonea.ped.usecase.parametres.QualificationCompetenceRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;

/**
 * Regroupe les gateways des liaisons (tables d'association) : ils implÃ©mentent
 * le port attendu par les cas d'usage et dÃ©lÃ¨guent au repository JDBC.
 *
 * <p>Cette classe avait Ã©tÃ© gÃ©nÃ©rÃ©e avec des types d'un ancien paquet
 * {@code fonea.ped.entity.liaison} qui n'existe plus, et avec des mÃ©thodes
 * absentes des ports actuels : le projet ne compilait donc plus. Elle est
 * dÃ©sormais alignÃ©e sur les ports rÃ©els.</p>
 */
public final class LiaisonGateways {

    private LiaisonGateways() {}

    public static class CompetencePosteGateway implements CompetencePosteRepository {
        private final CompetencePosteRepository delegate;

        public CompetencePosteGateway() { this(new JdbcCompetencePosteRepository()); }

        public CompetencePosteGateway(CompetencePosteRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public CompetencePoste sauvegarder(CompetencePoste liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<CompetencePoste> trouverParCompetence(String idCompetence) {
            return delegate.trouverParCompetence(idCompetence);
        }

        @Override
        public List<CompetencePoste> trouverParPoste(String idPoste) {
            return delegate.trouverParPoste(idPoste);
        }

        @Override
        public boolean existe(String idCompetence, String idPoste) {
            return delegate.existe(idCompetence, idPoste);
        }

        @Override
        public void supprimer(String idCompetence, String idPoste) {
            delegate.supprimer(idCompetence, idPoste);
        }
    }

    public static class QualificationCompetenceGateway implements QualificationCompetenceRepository {
        private final QualificationCompetenceRepository delegate;

        public QualificationCompetenceGateway() {
            this(new JdbcQualificationCompetenceRepository());
        }

        public QualificationCompetenceGateway(QualificationCompetenceRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public QualificationCompetence sauvegarder(QualificationCompetence liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<QualificationCompetence> trouverParQualification(String idQualification) {
            return delegate.trouverParQualification(idQualification);
        }

        @Override
        public List<QualificationCompetence> trouverParCompetence(String idCompetence) {
            return delegate.trouverParCompetence(idCompetence);
        }

        @Override
        public boolean existe(String idQualification, String idCompetence) {
            return delegate.existe(idQualification, idCompetence);
        }

        @Override
        public void supprimer(String idQualification, String idCompetence) {
            delegate.supprimer(idQualification, idCompetence);
        }
    }

    public static class CritereCompetenceGateway implements CritereCompetenceRepository {
        private final CritereCompetenceRepository delegate;

        public CritereCompetenceGateway() { this(new JdbcCritereCompetenceRepository()); }

        public CritereCompetenceGateway(CritereCompetenceRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public CritereCompetence sauvegarder(CritereCompetence liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<CritereCompetence> trouverParCritere(String idCritere) {
            return delegate.trouverParCritere(idCritere);
        }

        @Override
        public List<CritereCompetence> trouverParCompetence(String idCompetence) {
            return delegate.trouverParCompetence(idCompetence);
        }

        @Override
        public boolean existe(String idCritere, String idCompetence) {
            return delegate.existe(idCritere, idCompetence);
        }

        @Override
        public void supprimer(String idCritere, String idCompetence) {
            delegate.supprimer(idCritere, idCompetence);
        }
    }

    public static class CriterePrerequisGateway implements CriterePrerequisRepository {
        private final CriterePrerequisRepository delegate;

        public CriterePrerequisGateway() { this(new JdbcCriterePrerequisRepository()); }

        public CriterePrerequisGateway(CriterePrerequisRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public CriterePrerequis sauvegarder(CriterePrerequis liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<CriterePrerequis> trouverParCritere(String idCritere) {
            return delegate.trouverParCritere(idCritere);
        }

        @Override
        public List<CriterePrerequis> trouverParPrerequis(String idPrerequis) {
            return delegate.trouverParPrerequis(idPrerequis);
        }

        @Override
        public boolean existe(String idCritere, String idPrerequis) {
            return delegate.existe(idCritere, idPrerequis);
        }

        @Override
        public void supprimer(String idCritere, String idPrerequis) {
            delegate.supprimer(idCritere, idPrerequis);
        }
    }

    public static class CritereTechniqueLinguistiqueGateway
            implements CritereTechniqueLinguistiqueRepository {

        private final CritereTechniqueLinguistiqueRepository delegate;

        public CritereTechniqueLinguistiqueGateway() {
            this(new JdbcCritereTechniqueLinguistiqueRepository());
        }

        public CritereTechniqueLinguistiqueGateway(CritereTechniqueLinguistiqueRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public CritereTechniqueLinguistique sauvegarder(CritereTechniqueLinguistique liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<CritereTechniqueLinguistique> trouverParCritere(String idCritere) {
            return delegate.trouverParCritere(idCritere);
        }

        @Override
        public List<CritereTechniqueLinguistique> trouverParTechniqueLinguistique(
                String idTechniqueLinguistique) {
            return delegate.trouverParTechniqueLinguistique(idTechniqueLinguistique);
        }

        @Override
        public boolean existe(String idCritere, String idTechniqueLinguistique) {
            return delegate.existe(idCritere, idTechniqueLinguistique);
        }

        @Override
        public void supprimer(String idCritere, String idTechniqueLinguistique) {
            delegate.supprimer(idCritere, idTechniqueLinguistique);
        }
    }

    // ==================== Recrutement ====================

    // ==================== Transverses ====================

    public static class RolePermissionGateway implements RolePermissionRepository {
        private final RolePermissionRepository delegate;

        public RolePermissionGateway() { this(new JdbcRolePermissionRepository()); }

        public RolePermissionGateway(RolePermissionRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public RolePermission sauvegarder(RolePermission liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<RolePermission> trouverParRole(String idRole) {
            return delegate.trouverParRole(idRole);
        }

        @Override
        public List<RolePermission> trouverParPermission(String idPermission) {
            return delegate.trouverParPermission(idPermission);
        }

        @Override
        public boolean existe(String idRole, String idPermission) {
            return delegate.existe(idRole, idPermission);
        }

        @Override
        public void supprimer(String idRole, String idPermission) {
            delegate.supprimer(idRole, idPermission);
        }
    }

    public static class DecrochageMotifGateway implements DecrochageMotifRepository {
        private final DecrochageMotifRepository delegate;

        public DecrochageMotifGateway() { this(new JdbcDecrochageMotifRepository()); }

        public DecrochageMotifGateway(DecrochageMotifRepository delegate) {
            this.delegate = delegate;
        }

        @Override
        public DecrochageMotif sauvegarder(DecrochageMotif liaison) {
            return delegate.sauvegarder(liaison);
        }

        @Override
        public List<DecrochageMotif> trouverParDecrochage(String idDecrochage) {
            return delegate.trouverParDecrochage(idDecrochage);
        }

        @Override
        public List<DecrochageMotif> trouverParMotif(String idMotifDecrochage) {
            return delegate.trouverParMotif(idMotifDecrochage);
        }

        @Override
        public boolean existe(String idDecrochage, String idMotifDecrochage) {
            return delegate.existe(idDecrochage, idMotifDecrochage);
        }

        @Override
        public void supprimer(String idDecrochage, String idMotifDecrochage) {
            delegate.supprimer(idDecrochage, idMotifDecrochage);
        }
    }
}




