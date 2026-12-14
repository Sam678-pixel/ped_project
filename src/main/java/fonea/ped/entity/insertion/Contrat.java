package fonea.ped.entity.insertion;

import java.time.LocalDate;
import java.util.Objects;

import fonea.ped.entity.exceptions.ContratDejaTraiteException;

/**
 * Contrat de travail proposé à un diplômé à l'issue de son stage (RG-50 à RG-52).
 *
 * <p>Un seul contrat est rattaché à une insertion. Le contrat naît
 * {@code EN_ATTENTE} et devient {@code ACTIF} lorsque le diplômé l'accepte,
 * ou {@code REFUSE} lorsqu'il le refuse. La réponse est datée et le motif de
 * refus est conservé.</p>
 */
public class Contrat {

    private String idContrat;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Double salaire;
    private String idTypeContrat;
    private String idInsertion;
    private StatutContrat statutContrat;
    private LocalDate dateReponse;
    private String motifRefus;

    public Contrat(String idContrat, LocalDate dateDebut, LocalDate dateFin,
                   Double salaire, String idTypeContrat, String idInsertion) {
        this(idContrat, dateDebut, dateFin, salaire, idTypeContrat, idInsertion,
                StatutContrat.EN_ATTENTE);
    }

    public Contrat(String idContrat, LocalDate dateDebut, LocalDate dateFin,
                   Double salaire, String idTypeContrat, String idInsertion,
                   StatutContrat statutContrat) {
        this(idContrat, dateDebut, dateFin, salaire, idTypeContrat, idInsertion,
                statutContrat, null, null);
    }

    public Contrat(String idContrat, LocalDate dateDebut, LocalDate dateFin,
                   Double salaire, String idTypeContrat, String idInsertion,
                   StatutContrat statutContrat, LocalDate dateReponse,
                   String motifRefus) {
        this.idContrat = idContrat;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.salaire = salaire;
        this.idTypeContrat = idTypeContrat;
        this.idInsertion = idInsertion;
        this.statutContrat = statutContrat != null ? statutContrat : StatutContrat.EN_ATTENTE;
        this.dateReponse = dateReponse;
        this.motifRefus = motifRefus;
    }

    /**
     * Le diplômé accepte le contrat : celui-ci devient {@code ACTIF} et la
     * date de réponse est conservée (RG-52).
     */
    public void accepter(LocalDate date) {
        exigerEnAttente();
        this.statutContrat = StatutContrat.ACTIF;
        this.dateReponse = date != null ? date : LocalDate.now();
        this.motifRefus = null;
    }

    /**
     * Le diplômé refuse le contrat : celui-ci devient {@code REFUSE}. La date
     * de réponse est conservée et le motif, s'il est fourni, est enregistré.
     */
    public void refuser(LocalDate date, String motif) {
        exigerEnAttente();
        this.statutContrat = StatutContrat.REFUSE;
        this.dateReponse = date != null ? date : LocalDate.now();
        this.motifRefus = motif != null && !motif.isBlank() ? motif.trim() : null;
    }

    /** Le contrat est-il encore en attente de la réponse du diplômé ? */
    public boolean estEnAttente() {
        return statutContrat == StatutContrat.EN_ATTENTE;
    }

    /** Le contrat a-t-il été accepté par le diplômé ? */
    public boolean estAccepte() {
        return statutContrat == StatutContrat.ACTIF;
    }

    /** Le contrat a-t-il été refusé par le diplômé ? */
    public boolean estRefuse() {
        return statutContrat == StatutContrat.REFUSE;
    }

    private void exigerEnAttente() {
        if (statutContrat != StatutContrat.EN_ATTENTE) {
            throw new ContratDejaTraiteException(idContrat, statutContrat);
        }
    }

    public String getIdContrat() { return idContrat; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public Double getSalaire() { return salaire; }
    public String getIdTypeContrat() { return idTypeContrat; }
    public String getIdInsertion() { return idInsertion; }
    public StatutContrat getStatut() { return statutContrat; }
    public StatutContrat getStatutContrat() { return statutContrat; }
    public LocalDate getDateReponse() { return dateReponse; }
    public String getMotifRefus() { return motifRefus; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Contrat contrat = (Contrat) o;
        return Objects.equals(idContrat, contrat.idContrat);
    }
    @Override public int hashCode() { return Objects.hash(idContrat); }
    @Override public String toString() {
        return "Contrat{idContrat='" + idContrat + "', statut=" + statutContrat +
                ", salaire=" + salaire + "}";
    }
}

