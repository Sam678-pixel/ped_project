package fonea.ped.usecase.utilisateur.role;

public class RoleDto {
    private String type;
    private boolean actif;
    private String libelle;

    public RoleDto() {}

    public RoleDto(String type, boolean actif, String libelle) {
        this.type = type;
        this.actif = actif;
        this.libelle = libelle;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
}