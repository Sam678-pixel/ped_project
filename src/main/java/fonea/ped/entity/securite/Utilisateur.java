package fonea.ped.entity.securite;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Utilisateur = (idUtilisateur VARCHAR(50), email VARCHAR(50), password VARCHAR(50),
 *                derniereConnexion DATETIME, telephone VARCHAR(50), #idRole, actif BOOLEAN)
 */
public class Utilisateur {

    private String idUtilisateur;
    private String email;
    private String password;
    private LocalDateTime derniereConnexion;
    private String telephone;
    private String idRole;
    private boolean actif;

    public Utilisateur(String idUtilisateur, String email, String password,
                       String telephone, String idRole) {
        this(idUtilisateur, email, password, telephone, idRole, true);
    }

    public Utilisateur(String idUtilisateur, String email, String password,
                       String telephone, String idRole, boolean actif) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        this.idUtilisateur = idUtilisateur;
        this.email = email;
        this.password = password;
        this.telephone = telephone;
        this.idRole = idRole;
        this.actif = actif;
    }

    public void changerMotDePasse(String nouveauPassword) {
        if (nouveauPassword == null || nouveauPassword.isBlank()) {
            throw new IllegalArgumentException("Le nouveau mot de passe ne peut pas être vide.");
        }
        this.password = nouveauPassword;
    }

    public void enregistrerConnexion() {
        this.derniereConnexion = LocalDateTime.now();
    }

    public void changerRole(String idRole) {
        if (idRole == null || idRole.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du rôle est obligatoire.");
        }
        this.idRole = idRole;
    }

    /** Active le compte : l'utilisateur peut de nouveau se connecter. */
    public void activer() {
        this.actif = true;
    }

    /** Désactive le compte sans le supprimer. */
    public void desactiver() {
        this.actif = false;
    }

    public String getIdUtilisateur() { return idUtilisateur; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public String getTelephone() { return telephone; }
    public String getIdRole() { return idRole; }
    public boolean isActif() { return actif; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utilisateur that = (Utilisateur) o;
        return Objects.equals(idUtilisateur, that.idUtilisateur);
    }
    @Override public int hashCode() { return Objects.hash(idUtilisateur); }
    @Override public String toString() {
        return "Utilisateur{idUtilisateur='" + idUtilisateur +
                "', email='" + email + "', idRole='" + idRole + "'}";
    }
}

