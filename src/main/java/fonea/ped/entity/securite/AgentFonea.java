package fonea.ped.entity.securite;

import java.util.List;
import java.util.Objects;

import fonea.ped.entity.exceptions.ReferenceIntrouvableException;
import fonea.ped.usecase.utilisateur.permission.PermissionRepository;
import fonea.ped.usecase.utilisateur.permission.RolePermissionRepository;
import fonea.ped.usecase.parametres.RoleRepository;
import fonea.ped.usecase.utilisateur.UtilisateurRepository;

/**
 * AgentFonea = (idAgent VARCHAR(50), nom VARCHAR(50), prenom VARCHAR(50),
 *               fonction VARCHAR(50), #idUtilisateur, email VARCHAR(100),
 *               sexe VARCHAR(10), telephone VARCHAR(50), adresse VARCHAR(255))
 */
public class AgentFonea {

    private String idAgent;
    private String nom;
    private String prenom;
    private String fonction;
    private String idUtilisateur;
    private String email;
    private String sexe;
    private String telephone;
    private String adresse;

    /**
     * Constructeur historique conservÃ© pour les appels existants et les tests.
     * Les coordonnÃ©es (email, sexe, tÃ©lÃ©phone, adresse) restent nulles.
     */
    public AgentFonea(String idAgent, String nom, String prenom,
                      String fonction, String idUtilisateur) {
        this(idAgent, nom, prenom, fonction, idUtilisateur, null, null, null, null);
    }

    public AgentFonea(String idAgent, String nom, String prenom,
                      String fonction, String idUtilisateur,
                      String email, String sexe, String telephone, String adresse) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'agent est obligatoire.");
        }
        this.idAgent = idAgent;
        this.nom = nom;
        this.prenom = prenom;
        this.fonction = fonction;
        this.idUtilisateur = idUtilisateur;
        this.email = email;
        this.sexe = sexe;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public String getIdAgent() { return idAgent; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getFonction() { return fonction; }
    public String getIdUtilisateur() { return idUtilisateur; }
    public String getEmail() { return email; }
    public String getSexe() { return sexe; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AgentFonea that = (AgentFonea) o;
        return Objects.equals(idAgent, that.idAgent);
    }
    @Override public int hashCode() { return Objects.hash(idAgent); }
    @Override public String toString() {
        return "AgentFonea{idAgent='" + idAgent + "', nom='" + nom +
                "', prenom='" + prenom + "', email='" + email + "'}";
    }

    // ==================================================================
    // Module A â€” Gestion des utilisateurs internes (AdminSystÃ¨me)
    // Module B â€” Gestion des rÃ´les / profils
    //
    // Ces cas d'usage sont volontairement regroupÃ©s dans AgentFonea (aucune
    // classe supplÃ©mentaire) et s'appuient sur les dÃ©pÃ´ts existants.
    // ==================================================================

    public static final String STATUT_ACTIF = "ACTIF";
    public static final String STATUT_INACTIF = "INACTIF";

    /** Consulter la liste des utilisateurs internes. */
    public static List<Utilisateur> consulterUtilisateurs(UtilisateurRepository utilisateurs) {
        exigerDepot(utilisateurs, "utilisateurs");
        return utilisateurs.trouverTous();
    }

    /** Consulter les dÃ©tails d'un utilisateur. */
    public static Utilisateur consulterUtilisateur(UtilisateurRepository utilisateurs,
                                                   String idUtilisateur) {
        return utilisateurOuErreur(utilisateurs, idUtilisateur);
    }

    /** CrÃ©er un compte pour un nouvel agent. Le mot de passe doit dÃ©jÃ  Ãªtre encodÃ©. */
    public static Utilisateur creerUtilisateur(UtilisateurRepository utilisateurs,
                                               Utilisateur utilisateur) {
        exigerDepot(utilisateurs, "utilisateurs");
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur Ã  crÃ©er est obligatoire.");
        }
        String id = (utilisateur.getIdUtilisateur() == null
                || utilisateur.getIdUtilisateur().isBlank())
                ? utilisateurs.prochainId()
                : utilisateur.getIdUtilisateur();
        Utilisateur aEnregistrer = new Utilisateur(
                id,
                utilisateur.getEmail(),
                utilisateur.getPassword(),
                utilisateur.getTelephone(),
                utilisateur.getIdRole(),
                utilisateur.isActif());
        return utilisateurs.sauvegarder(aEnregistrer);
    }

    /** Modifier les informations d'un utilisateur existant. */
    public static Utilisateur modifierUtilisateur(UtilisateurRepository utilisateurs,
                                                  Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur Ã  modifier est obligatoire.");
        }
        Utilisateur existant = utilisateurOuErreur(utilisateurs, utilisateur.getIdUtilisateur());
        Utilisateur aEnregistrer = new Utilisateur(
                existant.getIdUtilisateur(),
                utilisateur.getEmail(),
                utilisateur.getPassword(),
                utilisateur.getTelephone(),
                utilisateur.getIdRole(),
                utilisateur.isActif());
        return utilisateurs.sauvegarder(aEnregistrer);
    }

    /** Activer un compte utilisateur. */
    public static Utilisateur activerUtilisateur(UtilisateurRepository utilisateurs,
                                                 String idUtilisateur) {
        Utilisateur utilisateur = utilisateurOuErreur(utilisateurs, idUtilisateur);
        utilisateur.activer();
        return utilisateurs.sauvegarder(utilisateur);
    }

    /** DÃ©sactiver un compte utilisateur sans le supprimer. */
    public static Utilisateur desactiverUtilisateur(UtilisateurRepository utilisateurs,
                                                    String idUtilisateur) {
        Utilisateur utilisateur = utilisateurOuErreur(utilisateurs, idUtilisateur);
        utilisateur.desactiver();
        return utilisateurs.sauvegarder(utilisateur);
    }

    /** RÃ©initialiser le mot de passe. Le mot de passe doit dÃ©jÃ  Ãªtre encodÃ©. */
    public static Utilisateur reinitialiserMotDePasse(UtilisateurRepository utilisateurs,
                                                      String idUtilisateur,
                                                      String nouveauMotDePasse) {
        Utilisateur utilisateur = utilisateurOuErreur(utilisateurs, idUtilisateur);
        utilisateur.changerMotDePasse(nouveauMotDePasse);
        return utilisateurs.sauvegarder(utilisateur);
    }

    /** Consulter l'Ã©tat d'un compte : {@link #STATUT_ACTIF} ou {@link #STATUT_INACTIF}. */
    public static String consulterStatutCompte(UtilisateurRepository utilisateurs,
                                               String idUtilisateur) {
        Utilisateur utilisateur = utilisateurOuErreur(utilisateurs, idUtilisateur);
        return utilisateur.isActif() ? STATUT_ACTIF : STATUT_INACTIF;
    }

    /** Afficher tous les rÃ´les. */
    public static List<Role> consulterRoles(RoleRepository roles) {
        exigerDepot(roles, "rÃ´les");
        return roles.trouverTous();
    }

    /** Consulter les dÃ©tails d'un rÃ´le. */
    public static Role consulterRole(RoleRepository roles, String idRole) {
        return roleOuErreur(roles, idRole);
    }

    /** CrÃ©er un nouveau rÃ´le. */
    public static Role creerRole(RoleRepository roles, Role role) {
        exigerDepot(roles, "rÃ´les");
        if (role == null) {
            throw new IllegalArgumentException("Le rÃ´le Ã  crÃ©er est obligatoire.");
        }
        String id = (role.getIdRole() == null || role.getIdRole().isBlank())
                ? roles.prochainId()
                : role.getIdRole();
        Role aEnregistrer = new Role(id, role.getCodeRole(), role.getLibelleRole(), role.isActif());
        return roles.sauvegarder(aEnregistrer);
    }

    /** Modifier le nom / la description d'un rÃ´le existant. */
    public static Role modifierRole(RoleRepository roles, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Le rÃ´le Ã  modifier est obligatoire.");
        }
        Role existant = roleOuErreur(roles, role.getIdRole());
        Role aEnregistrer = new Role(existant.getIdRole(), role.getCodeRole(),
                role.getLibelleRole(), role.isActif());
        return roles.sauvegarder(aEnregistrer);
    }

    /** RÃ©activer un rÃ´le. */
    public static Role activerRole(RoleRepository roles, String idRole) {
        Role role = roleOuErreur(roles, idRole);
        role.activer();
        return roles.sauvegarder(role);
    }

    /** DÃ©sactiver un rÃ´le sans le supprimer. */
    public static Role desactiverRole(RoleRepository roles, String idRole) {
        Role role = roleOuErreur(roles, idRole);
        role.desactiver();
        return roles.sauvegarder(role);
    }

    /** Afficher les utilisateurs associÃ©s Ã  un rÃ´le. */
    public static List<Utilisateur> consulterUtilisateursParRole(UtilisateurRepository utilisateurs,
                                                                 String idRole) {
        exigerDepot(utilisateurs, "utilisateurs");
        if (idRole == null || idRole.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du rÃ´le est obligatoire.");
        }
        return utilisateurs.trouverTous().stream()
                .filter(utilisateur -> idRole.equals(utilisateur.getIdRole()))
                .toList();
    }

    // ==================================================================
    // Module C - Catalogue des permissions (AdminSystÃ¨me)
    // ==================================================================

    /** Consulter le catalogue des permissions. */
    public static List<Permission> consulterPermissions(PermissionRepository permissions) {
        exigerDepot(permissions, "permissions");
        return permissions.trouverTous();
    }

    /** Consulter les dÃ©tails d'une permission. */
    public static Permission consulterPermission(PermissionRepository permissions,
                                                 String idPermission) {
        return permissionOuErreur(permissions, idPermission);
    }

    /** Ajouter une nouvelle permission. L'identifiant est gÃ©nÃ©rÃ© s'il est absent. */
    public static Permission creerPermission(PermissionRepository permissions,
                                             Permission permission) {
        exigerDepot(permissions, "permissions");
        if (permission == null) {
            throw new IllegalArgumentException("La permission Ã  crÃ©er est obligatoire.");
        }
        exigerCodeDisponible(permissions, permission.getCodePermission(), null);
        String id = (permission.getIdPermission() == null
                || permission.getIdPermission().isBlank())
                ? permissions.prochainId()
                : permission.getIdPermission();
        Permission aEnregistrer = new Permission(id, permission.getCodePermission(),
                permission.getDescription(), permission.isActif());
        return permissions.sauvegarder(aEnregistrer);
    }

    /** Modifier les mÃ©tadonnÃ©es (code, description) d'une permission existante. */
    public static Permission modifierPermission(PermissionRepository permissions,
                                                Permission permission) {
        if (permission == null) {
            throw new IllegalArgumentException("La permission Ã  modifier est obligatoire.");
        }
        Permission existante = permissionOuErreur(permissions, permission.getIdPermission());
        exigerCodeDisponible(permissions, permission.getCodePermission(),
                existante.getIdPermission());
        existante.modifier(permission.getCodePermission(), permission.getDescription());
        return permissions.sauvegarder(existante);
    }

    /** Rendre une permission indisponible sans la supprimer. */
    public static Permission desactiverPermission(PermissionRepository permissions,
                                                  String idPermission) {
        Permission permission = permissionOuErreur(permissions, idPermission);
        permission.desactiver();
        return permissions.sauvegarder(permission);
    }

    /** Ajouter une permission Ã  un rÃ´le. L'association est idempotente. */
    public static RolePermission associerPermissionRole(RolePermissionRepository liens,
                                                        RoleRepository roles,
                                                        PermissionRepository permissions,
                                                        String idRole,
                                                        String idPermission) {
        roleOuErreur(roles, idRole);
        permissionOuErreur(permissions, idPermission);
        exigerDepot(liens, "associations rÃ´le-permission");
        RolePermission liaison = new RolePermission(idRole, idPermission);
        return liens.existe(idRole, idPermission) ? liaison : liens.sauvegarder(liaison);
    }

    /** Retirer une permission d'un rÃ´le. */
    public static void retirerPermissionRole(RolePermissionRepository liens,
                                             RoleRepository roles,
                                             PermissionRepository permissions,
                                             String idRole,
                                             String idPermission) {
        roleOuErreur(roles, idRole);
        permissionOuErreur(permissions, idPermission);
        exigerDepot(liens, "associations rÃ´le-permission");
        if (!liens.existe(idRole, idPermission)) {
            throw new ReferenceIntrouvableException("Association rÃ´le-permission",
                    idRole + " / " + idPermission);
        }
        liens.supprimer(idRole, idPermission);
    }

    /** Voir les rÃ´les possÃ©dant une permission. */
    public static List<Role> consulterRolesParPermission(RoleRepository roles,
                                                         RolePermissionRepository liens,
                                                         PermissionRepository permissions,
                                                         String idPermission) {
        permissionOuErreur(permissions, idPermission);
        exigerDepot(roles, "rÃ´les");
        exigerDepot(liens, "associations rÃ´le-permission");
        return liens.trouverParPermission(idPermission).stream()
                .map(lien -> roles.trouverParId(lien.getIdRole()).orElse(null))
                .filter(Objects::nonNull)
                .distinct()
                .sorted(java.util.Comparator.comparing(Role::getCodeRole))
                .toList();
    }

    private static void exigerDepot(Object depot, String libelle) {
        if (depot == null) {
            throw new IllegalArgumentException("Le dÃ©pÃ´t " + libelle + " est obligatoire.");
        }
    }

    private static Utilisateur utilisateurOuErreur(UtilisateurRepository utilisateurs,
                                                   String idUtilisateur) {
        exigerDepot(utilisateurs, "utilisateurs");
        if (idUtilisateur == null || idUtilisateur.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'utilisateur est obligatoire.");
        }
        return utilisateurs.trouverParId(idUtilisateur)
                .orElseThrow(() -> new ReferenceIntrouvableException(
                        "Utilisateur", idUtilisateur));
    }

    private static Role roleOuErreur(RoleRepository roles, String idRole) {
        exigerDepot(roles, "rÃ´les");
        if (idRole == null || idRole.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du rÃ´le est obligatoire.");
        }
        return roles.trouverParId(idRole)
                .orElseThrow(() -> new ReferenceIntrouvableException("Role", idRole));
    }

    private static Permission permissionOuErreur(PermissionRepository permissions,
                                                 String idPermission) {
        exigerDepot(permissions, "permissions");
        if (idPermission == null || idPermission.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de la permission est obligatoire.");
        }
        return permissions.trouverParId(idPermission)
                .orElseThrow(() -> new ReferenceIntrouvableException(
                        "Permission", idPermission));
    }

    private static void exigerCodeDisponible(PermissionRepository permissions,
                                             String codePermission,
                                             String idPermissionExclu) {
        if (codePermission == null || codePermission.isBlank()) {
            throw new IllegalArgumentException("Le code de la permission est obligatoire.");
        }
        boolean dejaUtilise = permissions.trouverTous().stream()
                .anyMatch(permission -> codePermission.equalsIgnoreCase(
                        permission.getCodePermission())
                        && !Objects.equals(permission.getIdPermission(), idPermissionExclu));
        if (dejaUtilise) {
            throw new IllegalArgumentException(
                    "Une permission avec le code '" + codePermission + "' existe dÃ©jÃ .");
        }
    }
}




