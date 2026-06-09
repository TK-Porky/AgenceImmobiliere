package cm.agence.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Locataire {

    private Long       id;
    private String     nom;
    private String     prenom;
    private String     telephone;
    private String     email;
    private String     numPiece;
    private String     profession;
    private BigDecimal cautionVersee = BigDecimal.ZERO;

    private List<ContratBail> contrats = new ArrayList<>();

    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }
    public String getNom()                        { return nom; }
    public void setNom(String nom)                { this.nom = nom; }
    public String getPrenom()                     { return prenom; }
    public void setPrenom(String prenom)          { this.prenom = prenom; }
    public String getTelephone()                  { return telephone; }
    public void setTelephone(String telephone)    { this.telephone = telephone; }
    public String getEmail()                      { return email; }
    public void setEmail(String email)            { this.email = email; }
    public String getNumPiece()                   { return numPiece; }
    public void setNumPiece(String numPiece)      { this.numPiece = numPiece; }
    public String getProfession()                 { return profession; }
    public void setProfession(String profession)  { this.profession = profession; }
    public BigDecimal getCautionVersee()          { return cautionVersee; }
    public void setCautionVersee(BigDecimal c)    { this.cautionVersee = c; }
    public List<ContratBail> getContrats()        { return contrats; }
    public void setContrats(List<ContratBail> c)  { this.contrats = c; }
}
