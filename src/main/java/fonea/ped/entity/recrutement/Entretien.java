package fonea.ped.entity.recrutement;

import java.time.LocalDateTime;
import java.util.Objects;

import fonea.ped.entity.exceptions.AuteurDecisionObligatoireException;
import fonea.ped.entity.exceptions.EntretienDejaAnnuleException;
import fonea.ped.entity.exceptions.MotifCandidatureObligatoireException;

/**
 * Entretien d'un candidat présélectionné, planifié par l'entreprise (RG-40).
 *
 * <p>L'entretien porte le jour et l'heure retenus. Un report enregistre la
 * nouvelle date, l'auteur et le motif ; une annulation conserve également
 * l'auteur, la date et le motif (RG-29). Seuls les candidats présélectionnés
 * sont concernés (RG-40).</p>
 */
public class Entretien {

    private String idEntretien;
    private LocalDateTime dateHeure;
    private StatutEntretien statut;
    private String idSelection;
    private String idAuteur;
    private String motif;

    public Entretien(String idEntretien, LocalDateTime dateHeure,
                     StatutEntretien statut, String idSelection,
                     String idAuteur, String motif) {
        if (dateHeure == null) {
            throw new IllegalArgumentException(
                    "La date et l'heure de l'entretien sont obligatoires.");
        }
        this.idEntretien = idEntretien;
        this.dateHeure = dateHeure;
        this.statut = statut != null ? statut : StatutEntretien.PLANIFIE;
        this.idSelection = idSelection;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    /** Report de l'entretien : nouveau jour et nouvelle heure (RG-40). */
    public void reporter(LocalDateTime nouvelleDateHeure, String idAuteur, String motif) {
        if (statut == StatutEntretien.ANNULE) {
            throw new EntretienDejaAnnuleException(idEntretien);
        }
        if (nouvelleDateHeure == null) {
            throw new IllegalArgumentException(
                    "La nouvelle date et l'heure de l'entretien sont obligatoires.");
        }
        this.dateHeure = nouvelleDateHeure;
        this.statut = StatutEntretien.REPORTE;
        this.idAuteur = idAuteur;
        this.motif = motif;
    }

    /** Annulation de l'entretien par l'entreprise (RG-29, RG-40). */
    public void annuler(String idAuteur, String motif) {
        if (statut == StatutEntretien.ANNULE) {
            throw new EntretienDejaAnnuleException(idEntretien);
        }
        exigerAuteur(idAuteur);
        exigerMotif(motif);
        this.statut = StatutEntretien.ANNULE;
        this.idAuteur = idAuteur.trim();
        this.motif = motif.trim();
    }

    /** Vrai tant que l'entretien n'a pas été annulé. */
    public boolean estActif() {
        return statut == StatutEntretien.PLANIFIE || statut == StatutEntretien.REPORTE;
    }

    public boolean estAnnule() {
        return statut == StatutEntretien.ANNULE;
    }

    private static void exigerAuteur(String idAuteur) {
        if (idAuteur == null || idAuteur.isBlank()) {
            throw new AuteurDecisionObligatoireException();
        }
    }

    private static void exigerMotif(String motif) {
        if (motif == null || motif.isBlank()) {
            throw new MotifCandidatureObligatoireException();
        }
    }

    public String getIdEntretien() { return idEntretien; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public StatutEntretien getStatut() { return statut; }
    public String getIdSelection() { return idSelection; }
    public String getIdAuteur() { return idAuteur; }
    public String getMotif() { return motif; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entretien that = (Entretien) o;
        return Objects.equals(idEntretien, that.idEntretien);
    }

    @Override public int hashCode() { return Objects.hash(idEntretien); }

    @Override public String toString() {
        return "Entretien{idEntretien='" + idEntretien +
                "', statut='" + statut + "', dateHeure=" + dateHeure + "}";
    }
}

