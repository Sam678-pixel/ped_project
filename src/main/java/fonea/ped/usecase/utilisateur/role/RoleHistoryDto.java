package fonea.ped.usecase.utilisateur.role;

public class RoleHistoryDto {
    private Long id;
    private java.time.LocalDateTime dateAffectation;
    private String ancienRole;
    private String nouveauRole;
    private String utilisateur;

    public RoleHistoryDto() {}

    public RoleHistoryDto(Long id, java.time.LocalDateTime dateAffectation, String ancienRole, String nouveauRole, String utilisateur) {
        this.id = id;
        this.dateAffectation = dateAffectation;
        this.ancienRole = ancienRole;
        this.nouveauRole = nouveauRole;
        this.utilisateur = utilisateur;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public java.time.LocalDateTime getDateAffectation() { return dateAffectation; }
    public void setDateAffectation(java.time.LocalDateTime dateAffectation) { this.dateAffectation = dateAffectation; }
    public String getAncienRole() { return ancienRole; }
    public void setAncienRole(String ancienRole) { this.ancienRole = ancienRole; }
    public String getNouveauRole() { return nouveauRole; }
    public void setNouveauRole(String nouveauRole) { this.nouveauRole = nouveauRole; }
    public String getUtilisateur() { return utilisateur; }
    public void setUtilisateur(String utilisateur) { this.utilisateur = utilisateur; }
}