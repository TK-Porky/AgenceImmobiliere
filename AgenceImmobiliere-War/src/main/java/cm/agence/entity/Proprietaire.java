package cm.agence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "proprietaire")
public class Proprietaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(unique = true, length = 150)
    private String email;

    @Column(name = "num_piece", nullable = false, length = 50)
    private String numPiece;

    @Column(length = 200)
    private String adresse;

    @OneToMany(mappedBy = "proprietaire", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<BienImmobilier> biens = new java.util.ArrayList<>();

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
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public java.util.List<BienImmobilier> getBiens() { return biens; }
    public void setBiens(java.util.List<BienImmobilier> biens) { this.biens = biens; }
}