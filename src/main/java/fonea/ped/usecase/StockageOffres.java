package fonea.ped.usecase;

/**
 * Port de stockage des dossiers d'offres et de candidatures (RG-59 à RG-71).
 *
 * <p>Chaque offre possède un répertoire {@code {intitule}_{idOffre}} sous la
 * racine configurée. Les pièces d'une candidature sont rangées dans un
 * sous-dossier {@code {nom}_{prenom}} du répertoire de l'offre.</p>
 *
 * <p>Avant le dépôt de la candidature, l'identifiant de celle-ci n'existe pas
 * encore : les pièces sont donc écrites dans un dossier provisoire
 * {@code {nom}_{prenom}_{idDiplome}}, renommé en {@code {nom}_{prenom}} au
 * moment de la postulation.</p>
 */
public interface StockageOffres {

    /** Crée, si nécessaire, le répertoire de l'offre et renvoie son chemin. */
    String creerRepertoireOffre(String intitule, String idOffre);

    /** Chemin du répertoire de l'offre, sans le créer. */
    String cheminRepertoireOffre(String intitule, String idOffre);

    /**
     * Renomme le répertoire de l'offre lorsque son intitulé change.
     * Renvoie le chemin du répertoire après opération ; le crée s'il n'existait pas.
     */
    String renommerRepertoireOffre(String ancienIntitule, String nouvelIntitule, String idOffre);

    /** Supprime le répertoire de l'offre et tout son contenu. */
    void supprimerRepertoireOffre(String intitule, String idOffre);

    /**
     * Dossier provisoire d'un candidat avant le dépôt :
     * {@code {intitule}_{idOffre}/{nom}_{prenom}_{idDiplome}}.
     */
    String cheminDossierCandidatProvisoire(String intituleOffre, String idOffre,
                                           String nom, String prenom, String idDiplome);

    /**
     * Dossier définitif d'une candidature :
     * {@code {nom}_{prenom}}, suffixé par {@code _{idCandidature}} en cas
     * d'homonyme. Le dossier provisoire est renommé s'il existe.
     */
    String finaliserDossierCandidature(String intituleOffre, String idOffre,
                                       String nom, String prenom,
                                       String idDiplome, String idCandidature);

    /**
     * Écrit une pièce justificative dans le dossier donné et renvoie son
     * chemin absolu. Le format (PDF, JPEG ou PNG) et la taille (5 Mo) sont
     * vérifiés à partir du contenu binaire.
     */
    String stockerDocument(String cheminDossier, String idDocument,
                           String nomFichier, byte[] contenu);

    boolean existe(String chemin);

    byte[] lire(String chemin);

    void supprimerFichier(String chemin);
}

