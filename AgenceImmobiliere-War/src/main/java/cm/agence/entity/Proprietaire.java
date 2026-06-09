package cm.agence.entity;

import java.util.ArrayList;
import java.util.List;

public class Proprietaire {

    private Long   id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String numPiece;
    private String adresse;

    // Chargé à la demande par ProprietaireDAO.findAllWithBiens()
    private List<BienImmobilier> biens = new ArrayList<>();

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
    public String getAdresse()                    { return adresse; }
    public void setAdresse(String adresse)        { this.adresse = adresse; }
    public List<BienImmobilier> getBiens()        { return biens; }
    public void setBiens(List<BienImmobilier> b)  { this.biens = b; }
}
