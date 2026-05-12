package cm.agence.entity;

import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bien_immobilier")
public class BienImmobilier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_bien", nullable = false)
    private TypeBien typeBien;

    @Column(name = "superficie_m2", precision = 8, scale = 2)
    private BigDecimal superficieM2;

    @Column(nullable = false, length = 200)
    private String adresse;

    @Column(length = 100)
    private String quartier;

    @Column(name = "loyer_mensuel_fcfa", nullable = false, precision = 10, scale = 2)
    private BigDecimal loyerMensuelFcfa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private Proprietaire proprietaire;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('DISPONIBLE','LOUE','A_VENDRE','EN_TRAVAUX') DEFAULT 'DISPONIBLE'")
    private StatutBien statut = StatutBien.DISPONIBLE;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "photo_filename", length = 200)
    private String photoFilename;

    @OneToMany(mappedBy = "bien", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ContratBail> contrats = new ArrayList<>();

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public TypeBien getTypeBien() { return typeBien; }
    public void setTypeBien(TypeBien typeBien) { this.typeBien = typeBien; }
    public BigDecimal getSuperficieM2() { return superficieM2; }
    public void setSuperficieM2(BigDecimal superficieM2) { this.superficieM2 = superficieM2; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }
    public BigDecimal getLoyerMensuelFcfa() { return loyerMensuelFcfa; }
    public void setLoyerMensuelFcfa(BigDecimal loyerMensuelFcfa) { this.loyerMensuelFcfa = loyerMensuelFcfa; }
    public Proprietaire getProprietaire() { return proprietaire; }
    public void setProprietaire(Proprietaire proprietaire) { this.proprietaire = proprietaire; }
    public StatutBien getStatut() { return statut; }
    public void setStatut(StatutBien statut) { this.statut = statut; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoFilename() { return photoFilename; }
    public void setPhotoFilename(String photoFilename) { this.photoFilename = photoFilename; }
    public List<ContratBail> getContrats() { return contrats; }
    public void setContrats(List<ContratBail> contrats) { this.contrats = contrats; }
}