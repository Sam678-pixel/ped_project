package fonea.ped.entity.securite;

import java.util.Objects;

/**
 * Compte = (idCompte VARCHAR(50), #idAgent, login VARCHAR(100),
 *           password VARCHAR(255), profil VARCHAR(50))
 *
 * <p>Compte de connexion rattaché à un agent FONEA. Le login est unique en
 * base ; le mot de passe contient un hash (BCrypt), jamais le mot de passe en
 * clair.</p>
 */
public class Compte {

    private String idCompte;
    private String idAgent;
    private String login;
    private String password;
    private String profil;

    public Compte(String idCompte, String idAgent, String login,
                  String password, String profil) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login du compte est obligatoire.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe du compte est obligatoire.");
        }
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil du compte est obligatoire.");
        }
        this.idCompte = idCompte;
        this.idAgent = idAgent;
        this.login = login;
        this.password = password;
        this.profil = profil;
    }

    /** Remplace le hash du mot de passe (le caller fournit un hash, pas le clair). */
    public void changerMotDePasse(String nouveauPassword) {
        if (nouveauPassword == null || nouveauPassword.isBlank()) {
            throw new IllegalArgumentException("Le nouveau mot de passe ne peut pas être vide.");
        }
        this.password = nouveauPassword;
    }

    /** Change le profil associé au compte. */
    public void changerProfil(String profil) {
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil du compte est obligatoire.");
        }
        this.profil = profil;
    }

    public String getIdCompte() { return idCompte; }
    public String getIdAgent() { return idAgent; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public String getProfil() { return profil; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Compte compte = (Compte) o;
        return Objects.equals(idCompte, compte.idCompte);
    }

    @Override public int hashCode() { return Objects.hash(idCompte); }

    @Override public String toString() {
        return "Compte{idCompte='" + idCompte + "', idAgent='" + idAgent +
                "', login='" + login + "', profil='" + profil + "'}";
    }
}

