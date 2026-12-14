package fonea.ped.entity.recrutement;

/**
 * Statut d'un entretien planifié par l'entreprise (RG-40).
 *
 * <p>Un entretien est d'abord {@code PLANIFIE}, puis {@code REPORTE} en cas de
 * changement de jour et d'heure ; il devient {@code ANNULE} lorsque
 * l'entreprise le supprime.</p>
 */
public enum StatutEntretien {
    PLANIFIE,
    REPORTE,
    ANNULE
}

