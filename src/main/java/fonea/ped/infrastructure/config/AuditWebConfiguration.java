package fonea.ped.infrastructure.config;

import fonea.ped.interfaceAdapter.presenter.AuditRequestInterceptor;
import fonea.ped.usecase.utilisateur.Historique;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
public class AuditWebConfiguration implements WebMvcConfigurer {

    private final Historique historique;

    public AuditWebConfiguration(Historique historique) {
        this.historique = historique;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuditRequestInterceptor(historique));
    }
}
