package fonea.ped.entity.insertion;

/**
 * Statuts du contrat de travail proposé au diplômé (RG-50 à RG-52).
 *
 * <p>Le contrat est créé et envoyé au diplômé en une seule opération : il naît
 * donc {@code EN_ATTENTE}. Le diplômé l'accepte (le contrat devient
 * {@code ACTIF}) ou le refuse (le contrat devient {@code REFUSE}). Les statuts
 * {@code TERMINE} et {@code RESILIE} closes le cycle de vie d'un contrat actif.</p>
 */
public enum StatutContrat {
    /** Contrat proposé au diplômé, en attente de sa réponse. */
    EN_ATTENTE,
    /** Contrat accepté par le diplômé et en cours d'exécution. */
    ACTIF,
    /** Contrat refusé par le diplômé. */
    REFUSE,
    /** Contrat exécuté jusqu'à son terme. */
    TERMINE,
    /** Contrat rompu avant son terme. */
    RESILIE,
    /** Contrat désactivé. */
    INACTIVE
}

