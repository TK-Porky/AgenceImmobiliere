package cm.agence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "locataire")
public class Locataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(length = 150)
    private String email;

    @Column(name = "num_piece", nullable = false, length = 50)
    private String numPiece;

    @Column(length = 100)
    private String profession;

    @Column(name = "caution_versee", precision = 10, scale = 2)
    private BigDecimal cautionVersee = BigDecimal.ZERO;

    @OneToMany(mappedBy = "locataire", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ContratBail> contrats = new ArrayList<>();

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNumPiece() { return numPiece; }
    public void setNumPiece(String numPiece) { this.numPiece = numPiece; }
    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }
    public BigDecimal getCautionVersee() { return cautionVersee; }
    public void setCautionVersee(BigDecimal cautionVersee) { this.cautionVersee = cautionVersee; }
    public List<ContratBail> getContrats() { return contrats; }
    public void setContrats(List<ContratBail> contrats) { this.contrats = contrats; }
}