package fonea.ped.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.DocumentsIncompletsException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;
import fonea.ped.entity.exceptions.TransitionCandidatureImpossibleException;
import fonea.ped.entity.recrutement.*;

class CandidatureTest {

    private Document creerDocument(String id, String typeDocument) {
        return new Document(id, "/uploads/" + id + ".pdf", "D1", typeDocument);
    }

    private List<Document> documentsComplets() {
        return new ArrayList<>(List.of(
                creerDocument("DOC-CV", "CV"),
                creerDocument("DOC-ID", "IDENTITE"),
                creerDocument("DOC-DIP", "DIPLOME"),
                creerDocument("DOC-REC", "RECEPISSE"),
                creerDocument("DOC-PHO", "PHOTO")));
    }

    private Candidature creerCandidature(String id, StatutCandidature statut) {
        return new Candidature(id, LocalDate.now(), statut, "D1", "PUB1", documentsComplets());
    }

    @Test
    @DisplayName("Creer une candidature avec statut EN_ATTENTE par defaut")
    void doitAvoirStatutEnCoursParDefaut() {
        Candidature c = new Candidature("CAN1", null, null, "D1", "PUB1", documentsComplets());
        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.EN_ATTENTE);
    }

    @Test
    @DisplayName("Deposer une candidature complete")
    void doitDeposerCandidature() {
        Candidature c = new Candidature("CAN2", null, StatutCandidature.EN_ATTENTE,
                "D1", "PUB1", documentsComplets());
        c.deposer();
        assertThat(c.getDateDepot()).isEqualTo(LocalDate.now());
        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.EN_ATTENTE);
    }

    @Test
    @DisplayName("Refuser un depot sans les cinq documents RG-23")
    void refuseDepotIncomplet() {
        Candidature c = new Candidature("CAN2B", null, StatutCandidature.EN_ATTENTE,
                "D1", "PUB1", List.of(creerDocument("DOC-CV", "CV")));

        assertThatThrownBy(c::deposer).isInstanceOf(DocumentsIncompletsException.class);
        assertThat(c.getDateDepot()).isNull();
    }

    @Test
    @DisplayName("Refuser un second depot")
    void refuseDoubleDepot() {
        Candidature c = new Candidature("CAN2C", null, StatutCandidature.EN_ATTENTE,
                "D1", "PUB1", documentsComplets());
        c.deposer();

        assertThatThrownBy(c::deposer)
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("Changer le statut vers PRESELECTIONNEE")
    void doitPasserAPreselectionnee() {
        Candidature c = creerCandidature("CAN3", StatutCandidature.EN_ATTENTE);
        c.changerStatut(StatutCandidature.PRESELECTIONNEE);
        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.PRESELECTIONNEE);
    }

    @Test
    @DisplayName("Changer le statut vers SELECTIONNEE")
    void doitPasserASelectionnee() {
        Candidature c = creerCandidature("CAN4", StatutCandidature.PRESELECTIONNEE);
        c.changerStatut(StatutCandidature.SELECTIONNEE);
        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.SELECTIONNEE);
    }

    @Test
    @DisplayName("Refuser une transition hors circuit")
    void refuseTransitionHorsCircuit() {
        Candidature c = creerCandidature("CAN4B", StatutCandidature.EN_ATTENTE);

        assertThatThrownBy(() -> c.changerStatut(StatutCandidature.VALIDEE))
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("Rejeter une candidature avec auteur, date et motif")
    void doitRejeter() {
        Candidature c = creerCandidature("CAN5", StatutCandidature.EN_ATTENTE);
        LocalDateTime date = LocalDateTime.of(2026, 11, 12, 10, 30);

        c.rejeter("AG-1", date, "Dossier incomplet");

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.REJETEE);
        assertThat(c.getIdAuteurRejet()).isEqualTo("AG-1");
        assertThat(c.getDateRejet()).isEqualTo(date);
        assertThat(c.getMotifRejet()).isEqualTo("Dossier incomplet");
    }

    @Test
    @DisplayName("Retirer une candidature en attente (phase CANDIDATURE)")
    void doitRetirerUneCandidature() {
        Candidature c = creerCandidature("CAN6", StatutCandidature.EN_ATTENTE);
        LocalDateTime date = LocalDateTime.of(2026, 11, 12, 11, 0);

        c.retirer("D1", date, "Choix personnel");

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.DESISTEE);
        assertThat(c.getIdAuteurAnnulation()).isEqualTo("D1");
        assertThat(c.getDateAnnulation()).isEqualTo(date);
        assertThat(c.getMotifAnnulation()).isEqualTo("Choix personnel");
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.CANDIDATURE);
    }

    @Test
    @DisplayName("Annuler sa selection (phase SELECTION)")
    void doitAnnulerSaSelection() {
        Candidature c = creerCandidature("CAN7", StatutCandidature.SELECTIONNEE);

        c.retirer("D1", LocalDateTime.now(), "Autre opportunite");

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.DESISTEE);
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.SELECTION);
    }

    @Test
    @DisplayName("Refuser le retrait d'une candidature validee")
    void refuseRetraitApresValidation() {
        Candidature c = creerCandidature("CAN8", StatutCandidature.VALIDEE);

        assertThatThrownBy(() -> c.retirer("D1", LocalDateTime.now(), "Motif"))
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("Annuler une selection par l'entreprise")
    void doitAnnulerUneSelection() {
        Candidature c = creerCandidature("CAN9", StatutCandidature.SELECTIONNEE);

        c.annuler("ENT-1", LocalDateTime.now(), MotifsCandidature.ANNULATION_SELECTION);

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.ANNULEE);
        assertThat(c.getIdAuteurAnnulation()).isEqualTo("ENT-1");
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.SELECTION);
        assertThat(c.getMotifAnnulation()).isEqualTo(MotifsCandidature.ANNULATION_SELECTION);
    }

    @Test
    @DisplayName("Annuler une mise en stage par le responsable")
    void doitAnnulerUneMiseEnStage() {
        Candidature c = creerCandidature("CAN10", StatutCandidature.VALIDEE);

        c.annuler("AG-1", LocalDateTime.now(), MotifsCandidature.ANNULATION_MISE_EN_STAGE);

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.ANNULEE);
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.MISE_EN_STAGE);
    }

    @Test
    @DisplayName("Refuser l'annulation d'une candidature non selectionnee")
    void refuseAnnulationTropTot() {
        Candidature c = creerCandidature("CAN11", StatutCandidature.EN_ATTENTE);

        assertThatThrownBy(() -> c.annuler("AG-1", LocalDateTime.now(), "Motif"))
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("Marquer une candidature caduque enregistre le systeme")
    void doitMarquerCaduque() {
        Candidature c = creerCandidature("CAN12", StatutCandidature.EN_ATTENTE);

        c.marquerCaduque(MotifsCandidature.OFFRE_RETIREE);

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(c.getIdAuteurAnnulation()).isEqualTo(Candidature.AUTEUR_SYSTEME);
        assertThat(c.getDateAnnulation()).isNotNull();
        assertThat(c.getMotifAnnulation()).isEqualTo(MotifsCandidature.OFFRE_RETIREE);
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.CANDIDATURE);
    }

    @Test
    @DisplayName("Refuser la caducite apres la preselection (RG-27)")
    void refuseCaduciteApresPreselection() {
        Candidature c = creerCandidature("CAN13", StatutCandidature.SELECTIONNEE);

        assertThatThrownBy(() -> c.marquerCaduque(MotifsCandidature.OFFRE_RETIREE))
                .isInstanceOf(TransitionCandidatureImpossibleException.class);
    }

    @Test
    @DisplayName("La mise en stage ailleurs rend caduque une candidature selectionnee (RG-44)")
    void miseEnStageAilleursRendCaduqueUneSelection() {
        Candidature c = creerCandidature("CAN16", StatutCandidature.SELECTIONNEE);

        c.marquerCaduqueParMiseEnStage(MotifsCandidature.MISE_EN_STAGE_AILLEURS);

        assertThat(c.getStatutCandidature()).isEqualTo(StatutCandidature.CADUQUE);
        assertThat(c.getIdAuteurAnnulation()).isEqualTo(Candidature.AUTEUR_SYSTEME);
        assertThat(c.getMotifAnnulation())
                .isEqualTo(MotifsCandidature.MISE_EN_STAGE_AILLEURS);
        assertThat(c.getPhaseAnnulation()).isEqualTo(PhaseCandidature.SELECTION);
    }

    @Test
    @DisplayName("Refuser une decision sans motif")
    void refuseDecisionSansMotif() {
        Candidature c = creerCandidature("CAN14", StatutCandidature.EN_ATTENTE);

        assertThatThrownBy(() -> c.retirer("D1", LocalDateTime.now(), " "))
                .isInstanceOf(MotifCandidatureObligatoireException.class);
    }

    @Test
    @DisplayName("Refuser une decision sans auteur")
    void refuseDecisionSansAuteur() {
        Candidature c = creerCandidature("CAN15", StatutCandidature.EN_ATTENTE);

        assertThatThrownBy(() -> c.rejeter(null, LocalDateTime.now(), "Motif"))
                .isInstanceOf(AuteurDecisionObligatoireException.class);
    }

    @Test
    @DisplayName("Une candidature sans document n'est pas complete")
    void documentsIncompletsSiVide() {
        Candidature c = creerCandidature("CAN16", StatutCandidature.EN_ATTENTE);
        Candidature vide = new Candidature("CAN16B", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", Collections.emptyList());

        assertThat(c.sontDocumentsComplets()).isTrue();
        assertThat(vide.sontDocumentsComplets()).isFalse();
    }

    @Test
    @DisplayName("Les cinq documents RG-23 sont obligatoires")
    void documentsCompletsAvecLesCinqPieces() {
        Candidature c = creerCandidature("CAN17", StatutCandidature.EN_ATTENTE);
        assertThat(c.sontDocumentsComplets()).isTrue();
    }

    @Test
    @DisplayName("Documents incomplets s'il manque la piece d'identite")
    void documentsIncompletsSansIdentite() {
        List<Document> documents = documentsComplets();
        documents.removeIf(doc -> "IDENTITE".equals(doc.getIdTypeDocument()));
        Candidature c = new Candidature("CAN18", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", documents);

        assertThat(c.sontDocumentsComplets()).isFalse();
    }

    @Test
    @DisplayName("Documents incomplets s'il manque le recepisse ou la photo")
    void documentsIncompletsSansRecepisseNiPhoto() {
        List<Document> documents = documentsComplets();
        documents.removeIf(doc -> "RECEPISSE".equals(doc.getIdTypeDocument())
                || "PHOTO".equals(doc.getIdTypeDocument()));
        Candidature c = new Candidature("CAN19", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", documents);

        assertThat(c.sontDocumentsComplets()).isFalse();
    }

    @Test
    @DisplayName("Ajouter un document")
    void doitAjouterDocument() {
        Candidature c = new Candidature("CAN20", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", new ArrayList<>());
        Document doc = creerDocument("DOC20", "CV");
        c.ajouterDocument(doc);
        assertThat(c.getDocuments()).hasSize(1).first().isEqualTo(doc);
    }

    @Test
    @DisplayName("Ne pas ajouter deux fois le meme document")
    void nePasAjouterDocumentEnDouble() {
        Candidature c = new Candidature("CAN21", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", new ArrayList<>());
        Document doc = creerDocument("DOC21", "CV");
        c.ajouterDocument(doc);
        c.ajouterDocument(creerDocument("DOC21", "CV"));
        assertThat(c.getDocuments()).hasSize(1);
    }

    @Test
    @DisplayName("Refuser un document null")
    void refuserDocumentNull() {
        Candidature c = new Candidature("CAN22", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", new ArrayList<>());
        assertThatThrownBy(() -> c.ajouterDocument(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Supprimer un document par son identifiant")
    void doitSupprimerDocument() {
        Candidature c = new Candidature("CAN23", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", new ArrayList<>());
        c.ajouterDocument(creerDocument("DOC22", "CV"));
        c.ajouterDocument(creerDocument("DOC23", "IDENTITE"));
        c.supprimerDocument("DOC22");
        assertThat(c.getDocuments()).hasSize(1);
        assertThat(c.getDocuments().get(0).getIdDocument()).isEqualTo("DOC23");
    }

    @Test
    @DisplayName("Equals et hashCode sur idCandidature")
    void equalsHashCode() {
        List<Document> docs = documentsComplets();
        Candidature c1 = new Candidature("CAN24", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", docs);
        Candidature c2 = new Candidature("CAN24", LocalDate.now(),
                StatutCandidature.PRESELECTIONNEE, "D2", "PUB2", docs);
        Candidature c3 = new Candidature("CAN25", LocalDate.now(),
                StatutCandidature.EN_ATTENTE, "D1", "PUB1", docs);
        assertThat(c1).isEqualTo(c2);
        assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
        assertThat(c1).isNotEqualTo(c3);
    }
}


