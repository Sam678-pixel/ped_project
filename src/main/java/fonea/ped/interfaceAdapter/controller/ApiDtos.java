package fonea.ped.interfaceAdapter.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO d'entrée de l'API HTTP.
 *
 * <p>Les contrôleurs n'exposent jamais directement les objets du domaine : cela
 * évite de lier le contrat HTTP au modèle métier et empêche un client de forger
 * des identifiants ou des statuts (par exemple un statut {@code ACTIVE} sur une
 * convention qu'il crée).</p>
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    // ==================== Authentification ====================

    public record Login(String email, String motDePasse) {
    }

    public record Jeton(String jeton,
                        String type,
                        long expirationSecondes,
                        String idSession,
                        String idUtilisateur,
                        String email,
                        String role) {
    }

    public record UtilisateurConnecte(String idUtilisateur,
                                      String email,
                                      String role,
                                      List<String> autorites) {
    }

    public record Erreur(int statut, String message) {
    }

    // ==================== Convention ====================

    public record CreerConvention(LocalDate dateEffet,
                                  Double tauxFonea,
                                  Double tauxEntreprise,
                                  String idTypeConvention,
                                  String idProgramme,
                                  String idEntreprise) {
    }

    public record ResilierConvention(String idMotifResiliation, String precision) {
    }

    // ==================== Offre ====================

    public record CreerOffre(String intitule,
                             String description,
                             String villeStage,
                             Integer duree,
                             Integer nbrePlaces,
                             LocalDate dateCloture,
                             String idConvention,
                             String idDomaine,
                             String idPoste,
                             String idMetier,
                             String idSecteur,
                             String idEntreprise,
                             List<String> idsCompetences,
                             List<String> idsCriteres,
                             List<String> idsPrerequis,
                             List<String> idsQualifications) {
    }

    public record ModifierOffre(int version,
                                String intitule,
                                String description,
                                String villeStage,
                                Integer duree,
                                Integer nbrePlaces,
                                LocalDate dateCloture,
                                String idConvention,
                                String idDomaine,
                                String idPoste,
                                List<String> idsCompetences,
                                List<String> idsCriteres,
                                List<String> idsPrerequis,
                                List<String> idsQualifications) {
    }

    public record ActionOffre(int version) {
    }

    public record ValiderOffre(int version, LocalDate dateCloture) {
    }

    // ==================== Recrutement ====================

    public record Document(String idDocument, String cheminFichier, String idTypeDocument) {
    }

    public record Postuler(String idDiplome, String idOffre, List<Document> documents) {
    }

    public record RetirerCandidature(String motif) {
    }

    public record RejeterCandidature(String motif) {
    }

    public record Preselectionner(String idCandidature) {
    }

    public record Selectionner(String idPreselection) {
    }

    // ==================== Entretiens et sélection ====================

    public record PlanifierEntretien(LocalDateTime dateHeure) {
    }

    public record ReporterEntretien(LocalDateTime dateHeure, String motif) {
    }

    public record AnnulerEntretien(String motif) {
    }

    public record AnnulerSelection(String motif) {
    }

    public record AffectationPreselection(String idAgent, List<String> idCandidatures) {
    }

    public record RepartitionPreselection(List<AffectationPreselection> affectations) {
    }

    // ==================== Mise en stage ====================

    public record MettreEnStage(String idSelection,
                                LocalDate dateDebut,
                                LocalDate dateFinStage) {
    }

    public record AnnulerMiseEnStage(String motif) {
    }

    public record DeclarerDecrochage(String idMotifDecrochage) {
    }

    public record RenouvelerStage(LocalDate nouvelleDateDebut, LocalDate nouvelleDateFin) {
    }

    // ==================== Insertion ====================

    public record Inserer(String idMiseStage,
                          String idPoste,
                          String idTypeContrat,
                          LocalDate dateEmbauche,
                          LocalDate dateDebutContrat,
                          LocalDate dateFinContrat,
                          Double salaire) {
    }

    public record RefuserContrat(String motif) {
    }

    public record ContratVue(String idContrat,
                             String idInsertion,
                             LocalDate dateDebut,
                             LocalDate dateFin,
                             Double salaire,
                             String idTypeContrat,
                             String statutContrat,
                             LocalDate dateReponse,
                             String motifRefus) {
    }

    public record InsertionVue(String idInsertion,
                               LocalDate dateEmbauche,
                               String idPoste,
                               String idMiseStage) {
    }

    // ==================== Vues de consultation ====================

    public record ConventionVue(String idConvention,
                                LocalDate dateEffet,
                                Double tauxFonea,
                                Double tauxEntreprise,
                                String statutConvention,
                                String idTypeConvention,
                                String idEntreprise,
                                String hashPdf) {
    }

    public record OffreVue(String idOffre,
                           String intitule,
                           String description,
                           String villeStage,
                           Integer dureeMois,
                           String statutOffre,
                           Integer nbrePlaces,
                           String idPoste,
                           String idDomaine,
                           String idConvention,
                           LocalDate dateCloture,
                           int version,
                           String idCreateur,
                           String idDernierModificateur,
                           String idValidateur,
                           java.time.LocalDateTime dateCreation,
                           java.time.LocalDateTime dateSoumission,
                           java.time.LocalDateTime dateValidation,
                           java.time.LocalDateTime dateDerniereModification,
                           boolean dejaPubliee) {
    }

    public record OffreImageVue(String idImage, String url, int ordre,
                                java.time.LocalDateTime dateAjout) {
    }

    public record RetraitOffreVue(String idOffre, String statutOffre, int version,
                                  int candidaturesAnnulees) {
    }

    public record CandidatureVue(String idCandidature,
                                 LocalDate dateDepot,
                                 String statutCandidature,
                                 String idDiplome,
                                 String idPublication,
                                 List<Document> documents,
                                 String idAuteurAnnulation,
                                 LocalDateTime dateAnnulation,
                                 String motifAnnulation,
                                 String phaseAnnulation,
                                 String idAuteurRejet,
                                 LocalDateTime dateRejet,
                                 String motifRejet) {
    }

    public record PreselectionVue(String idPreselection,
                                  LocalDate datePreselection,
                                  String statutPreselection,
                                  String idAgent,
                                  String idCandidature,
                                  String idLot,
                                  LocalDate dateValidation,
                                  LocalDate dateFinValidite) {
    }

    public record LotPreselectionVue(String idLot,
                                     String idOffre,
                                     String idAgent,
                                     int quota,
                                     String statut,
                                     LocalDate dateValidation,
                                     List<String> idCandidatures) {
    }

    public record PropositionRepartitionVue(String idOffre,
                                            List<AffectationPreselection> affectations,
                                            String suggestionAssistant) {
    }

    public record PreselectionOffreVue(String idOffre,
                                       boolean validee,
                                       int nombreLots,
                                       int lotsValides,
                                       List<PreselectionVue> preselections) {
    }

    public record SelectionVue(String idSelection,
                               LocalDate dateSelection,
                               String statutSelection,
                               String idPreselection,
                               String idAuteurAnnulation,
                               LocalDateTime dateAnnulation,
                               String motifAnnulation) {
    }

    public record EntretienVue(String idEntretien,
                               String idSelection,
                               String idPreselection,
                               LocalDateTime dateHeure,
                               String statutEntretien,
                               String idAuteur,
                               String motif) {
    }

    public record MiseEnStageVue(String idMiseStage,
                                 LocalDate dateDebut,
                                 LocalDate dateFin,
                                 String statutStage,
                                 String idSelection,
                                 String idEntreprise,
                                 String idAuteurAnnulation,
                                 LocalDateTime dateAnnulation,
                                 String motifAnnulation) {
    }

    public record StatistiqueVue(long nombreCandidatures,
                                 Map<String, Long> candidaturesParStatut,
                                 long nombreStagesEnCours,
                                 long nombreStagesTermines,
                                 long nombreDecrochages,
                                 long nombreInsertions,
                                 double tauxInsertion) {
    }

    public record NotificationVue(String idNotification,
                                  String typeNotification,
                                  String message,
                                  boolean lue,
                                  LocalDateTime dateEnvoi) {
    }

    public record CompteurNotificationsVue(long total, long nonLues) {
    }

    // ==================== Diplôme / Entreprise ====================

    public record CreerDiplome(String nom,
                               String prenom,
                               LocalDate dateNaissance,
                               String sexe,
                               String niveauDiplome,
                               String anneeObtention,
                               String filiere,
                               String idUtilisateur) {
    }

    public record CreerEntreprise(String raisonSocial,
                                  String adresse,
                                  String niu,
                                  String idUtilisateur,
                                  List<String> idsSecteurs) {
    }

    // ==================== Module A — Utilisateurs internes ====================

    public record CreerUtilisateur(String email,
                                   String motDePasse,
                                   String telephone,
                                   String idRole) {
    }

    public record ModifierUtilisateur(String email,
                                      String motDePasse,
                                      String telephone,
                                      String idRole,
                                      Boolean actif) {
    }

    public record ReinitialiserMotDePasse(String nouveauMotDePasse) {
    }

    public record UtilisateurVue(String idUtilisateur,
                                 String email,
                                 String telephone,
                                 String idRole,
                                 boolean actif) {
    }

    public record StatutCompteVue(String idUtilisateur, String statut) {
    }

    // ==================== Module B — Rôles ====================

    public record CreerRole(String codeRole, String libelleRole) {
    }

    public record ModifierRole(String codeRole, String libelleRole) {
    }

    public record RoleVue(String idRole, String codeRole, String libelleRole, boolean actif) {
    }

    // ==================== Module C - Permissions ====================

    public record CreerPermission(String codePermission, String description) {
    }

    public record ModifierPermission(String codePermission, String description) {
    }

    public record PermissionVue(String idPermission,
                                String codePermission,
                                String description,
                                boolean actif) {
    }
}

