package fonea.ped.usecase.parametres;

import java.util.List;
import java.util.Optional;

import fonea.ped.entity.convention.model.Programme;
public interface ProgrammeRepository {
	
	Programme sauvegarder(Programme programme);

    Optional<Programme> trouverParId(String idProgramme);

    List<Programme> trouverTous();

    boolean existeParId(String idProgramme);

    String prochainId();
}

