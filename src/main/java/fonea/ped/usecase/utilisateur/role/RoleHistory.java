package fonea.ped.usecase.utilisateur.role;

import java.time.LocalDateTime;

import fonea.ped.entity.securite.Utilisateur;

public class RoleHistory {

    private Long id;

    private Utilisateur utilisateur;

    private String ancienRoleType;

    private String nouveauRoleType;

    private LocalDateTime dateAffectation;

    // Default constructor
    public RoleHistory() {}

    public RoleHistory(Utilisateur utilisateur, String ancienRoleType, String nouveauRoleType, LocalDateTime dateAffectation) {
        this.utilisateur = utilisateur;
        this.ancienRoleType = ancienRoleType;
        this.nouveauRoleType = nouveauRoleType;
        this.dateAffectation = dateAffectation;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public String getAncienRoleType() { return ancienRoleType; }
    public void setAncienRoleType(String ancienRoleType) { this.ancienRoleType = ancienRoleType; }
    public String getNouveauRoleType() { return nouveauRoleType; }
    public void setNouveauRoleType(String nouveauRoleType) { this.nouveauRoleType = nouveauRoleType; }
    public LocalDateTime getDateAffectation() { return dateAffectation; }
    public void setDateAffectation(LocalDateTime dateAffectation) { this.dateAffectation = dateAffectation; }
}
