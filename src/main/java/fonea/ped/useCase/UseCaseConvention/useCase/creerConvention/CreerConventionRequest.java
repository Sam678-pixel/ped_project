package fonea.ped.useCase.UseCaseConvention.useCase.creerConvention;

import java.time.LocalDate;

import fonea.ped.domain.convention.model.TypeConvention;

public class CreerConventionRequest {

    private final LocalDate dateEffet;
    private final Double tauxFonea;
    private final Double tauxEntreprise;
    private final String idEntreprise;
    private final TypeConvention typeConvention;
    private final String idProgramme;
    private final byte[] contenuPdf;
    private final String nomFichierPdf;

    public CreerConventionRequest(LocalDate dateEffet,
                                  Double tauxFonea,
                                  Double tauxEntreprise,
                                  String idEntreprise,
                                  TypeConvention typeConvention,
                                  String idProgramme,
                                  byte[] contenuPdf,
                                  String nomFichierPdf) {
        this.dateEffet = dateEffet;
        this.tauxFonea = tauxFonea;
        this.tauxEntreprise = tauxEntreprise;
        this.idEntreprise = idEntreprise;
        this.typeConvention = typeConvention;
        this.idProgramme = idProgramme;
        this.contenuPdf = contenuPdf;
        this.nomFichierPdf = nomFichierPdf;
    }

    public LocalDate getDateEffet() { return dateEffet; }
    public Double getTauxFonea() { return tauxFonea; }
    public Double getTauxEntreprise() { return tauxEntreprise; }
    public String getIdEntreprise() { return idEntreprise; }
    public TypeConvention getTypeConvention() { return typeConvention; }
    public String getIdProgramme() { return idProgramme; }
    public byte[] getContenuPdf() { return contenuPdf; }
    public String getNomFichierPdf() { return nomFichierPdf; }
}
