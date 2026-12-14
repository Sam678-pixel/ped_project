package fonea.ped.interfaceAdapter.presenter;

import fonea.ped.usecase.utilisateur.Historique;
import fonea.ped.usecase.utilisateur.HistoriqueEvenement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

/** Enregistre les mutations administratives réussies dans le journal d'audit. */
public class AuditRequestInterceptor implements HandlerInterceptor {

    private static final String ATTRIBUT_DEBUT = AuditRequestInterceptor.class.getName() + ".debut";
    private final Historique historique;

    public AuditRequestInterceptor(Historique historique) {
        this.historique = historique;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (estMutationAdmin(request)) request.setAttribute(ATTRIBUT_DEBUT, Boolean.TRUE);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception exception) {
        if (!Boolean.TRUE.equals(request.getAttribute(ATTRIBUT_DEBUT))
                || response.getStatus() < 200 || response.getStatus() >= 400) return;
        String[] segments = request.getRequestURI().split("/");
        String entite = entite(segments);
        String idEntite = identifiant(segments, entite);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String administrateur = auth == null || !auth.isAuthenticated() ? null : auth.getName();
        String type = request.getMethod() + "_" + entite;
        String description = request.getMethod() + " " + request.getRequestURI()
                + " (HTTP " + response.getStatus() + ")";
        historique.enregistrer(new HistoriqueEvenement(null, type, entite, idEntite,
                administrateur, description, LocalDateTime.now()));
    }

    private boolean estMutationAdmin(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        boolean mutation = "POST".equals(method) || "PUT".equals(method)
                || "PATCH".equals(method) || "DELETE".equals(method);
        return mutation && (uri.startsWith("/api/roles") || uri.startsWith("/api/permissions")
                || uri.startsWith("/api/utilisateurs") || uri.startsWith("/api/systeme"));
    }

    private String entite(String[] segments) {
        for (String segment : segments) {
            if ("roles".equals(segment)) return "ROLE";
            if ("permissions".equals(segment)) return "PERMISSION";
            if ("utilisateurs".equals(segment)) return "UTILISATEUR";
        }
        return "SYSTEME";
    }

    private String identifiant(String[] segments, String entite) {
        String parent = switch (entite) {
            case "ROLE" -> "roles";
            case "PERMISSION" -> "permissions";
            case "UTILISATEUR" -> "utilisateurs";
            default -> null;
        };
        if (parent != null) {
            for (int i = 0; i < segments.length - 1; i++) {
                if (parent.equals(segments[i]) && !"role".equals(segments[i + 1])) return segments[i + 1];
            }
        }
        return null;
    }
}
