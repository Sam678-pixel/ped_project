package fonea.ped.useCase.useCaseInsertion.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import fonea.ped.useCase.useCaseInsertion.ports.ContratRepository;
import fonea.ped.useCase.useCaseInsertion.ports.InsertionRepository;
import fonea.ped.useCase.useCaseMiseEnStage.service.ChaineRecrutement;

/**
 * Résout la chaîne métier {@code Contrat → Insertion → Mise en stage →
 * Sélection → … → Entreprise / Diplômé}.
 *
 * <p>Elle étend {@link ChaineRecrutement} au module Insertion afin que les
 * contrôleurs puissent vérifier que l'entreprise ne consulte que ses contrats
 * et que le diplômé ne répond qu'à ses propres contrats (RG-55).</p>
 */
@Service
public class ChaineInsertion {

    private final InsertionRepository insertionRepository;
    private final ContratRepository contratRepository;
    private final ChaineRecrutement chaineRecrutement;

    public ChaineInsertion(InsertionRepository insertionRepository,
                           ContratRepository contratRepository,
                           ChaineRecrutement chaineRecrutement) {
        this.insertionRepository = insertionRepository;
        this.contratRepository = contratRepository;
        this.chaineRecrutement = chaineRecrutement;
    }

    /** @return l'entreprise propriétaire de la mise en stage. */
    public Optional<String> entrepriseDeLaMiseEnStage(String idMiseStage) {
        return chaineRecrutement.entrepriseDeLaMiseEnStage(idMiseStage);
    }

    /** @return le diplômé propriétaire de la mise en stage. */
    public Optional<String> diplomeDeLaMiseEnStage(String idMiseStage) {
        return chaineRecrutement.diplomeDeLaMiseEnStage(idMiseStage);
    }

    /** @return l'entreprise propriétaire de l'insertion. */
    public Optional<String> entrepriseDeLInsertion(String idInsertion) {
        return insertionRepository.trouverParId(idInsertion)
                .flatMap(insertion -> entrepriseDeLaMiseEnStage(insertion.getIdMiseStage()));
    }

    /** @return le diplômé propriétaire de l'insertion. */
    public Optional<String> diplomeDeLInsertion(String idInsertion) {
        return insertionRepository.trouverParId(idInsertion)
                .flatMap(insertion -> diplomeDeLaMiseEnStage(insertion.getIdMiseStage()));
    }

    /** @return l'entreprise propriétaire du contrat. */
    public Optional<String> entrepriseDuContrat(String idContrat) {
        return contratRepository.trouverParId(idContrat)
                .flatMap(contrat -> entrepriseDeLInsertion(contrat.getIdInsertion()));
    }

    /** @return le diplômé propriétaire du contrat. */
    public Optional<String> diplomeDuContrat(String idContrat) {
        return contratRepository.trouverParId(idContrat)
                .flatMap(contrat -> diplomeDeLInsertion(contrat.getIdInsertion()));
    }
}
