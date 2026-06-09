package cm.agence.entity;

import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BienImmobilier {

    private Long        id;
    private String      reference;
    private TypeBien    typeBien;
    private BigDecimal  superficieM2;
    private String      adresse;
    private String      quartier;
    private BigDecimal  loyerMensuelFcfa;
    private Proprietaire proprietaire;
    private StatutBien  statut  = StatutBien.DISPONIBLE;
    private String      description;
    private String      photoFilename;

    // Chargé par BienImmobilierDAO.findAllForOccupationReport()
    private List<ContratBail> contrats = new ArrayList<>();
    // Champ transient pour le rapport d'occupation
    private String locataireActifNom;

    public Long getId()                              { return id; }
    public void setId(Long id)                       { this.id = id; }
    public String getReference()                     { return reference; }
    public void setReference(String reference)       { this.reference = reference; }
    public TypeBien getTypeBien()                    { return typeBien; }
    public void setTypeBien(TypeBien typeBien)       { this.typeBien = typeBien; }
    public BigDecimal getSuperficieM2()              { return superficieM2; }
    public void setSuperficieM2(BigDecimal s)        { this.superficieM2 = s; }
    public String getAdresse()                       { return adresse; }
    public void setAdresse(String adresse)           { this.adresse = adresse; }
    public String getQuartier()                      { return quartier; }
    public void setQuartier(String quartier)         { this.quartier = quartier; }
    public BigDecimal getLoyerMensuelFcfa()          { return loyerMensuelFcfa; }
    public void setLoyerMensuelFcfa(BigDecimal l)    { this.loyerMensuelFcfa = l; }
    public Proprietaire getProprietaire()            { return proprietaire; }
    public void setProprietaire(Proprietaire p)      { this.proprietaire = p; }
    public StatutBien getStatut()                    { return statut; }
    public void setStatut(StatutBien statut)         { this.statut = statut; }
    public String getDescription()                   { return description; }
    public void setDescription(String description)   { this.description = description; }
    public String getPhotoFilename()                 { return photoFilename; }
    public void setPhotoFilename(String f)           { this.photoFilename = f; }
    public List<ContratBail> getContrats()           { return contrats; }
    public void setContrats(List<ContratBail> c)     { this.contrats = c; }
    public String getLocataireActifNom()             { return locataireActifNom; }
    public void setLocataireActifNom(String n)       { this.locataireActifNom = n; }
}
