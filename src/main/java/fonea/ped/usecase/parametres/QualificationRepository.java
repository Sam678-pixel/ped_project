package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.Offres.Qualification;

public interface QualificationRepository {
	Qualification sauvegarder(Qualification qualification);
    Optional<Qualification> trouverParId(String idQualification);
    List<Qualification> trouverToutes();
    boolean existeParId(String idQualification);
    String prochainId();

}

