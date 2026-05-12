package cm.agence.entity;

import cm.agence.enums.ModePaiement;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "paiement_loyer")
public class PaiementLoyer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id", nullable = false)
    private ContratBail contrat;

    @Column(name = "mois_concerne", nullable = false, length = 7)
    private String moisConcerne; // AAAA-MM

    @Column(name = "montant_paye", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantPaye;

    @Column(name = "date_paiement", nullable = false)
    private LocalDate datePaiement = LocalDate.now();

    @Enumerated(EnumType.STRING)
    private ModePaiement mode;

    @Column(name = "numero_quittance", unique = true, nullable = false, length = 20)
    private String numeroQuittance;

    @Column(name = "penalite_retard", precision = 8, scale = 2)
    private BigDecimal penaliteRetard = BigDecimal.ZERO;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ContratBail getContrat() { return contrat; }
    public void setContrat(ContratBail contrat) { this.contrat = contrat; }
    public String getMoisConcerne() { return moisConcerne; }
    public void setMoisConcerne(String moisConcerne) { this.moisConcerne = moisConcerne; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }
    public ModePaiement getMode() { return mode; }
    public void setMode(ModePaiement mode) { this.mode = mode; }
    public String getNumeroQuittance() { return numeroQuittance; }
    public void setNumeroQuittance(String numeroQuittance) { this.numeroQuittance = numeroQuittance; }
    public BigDecimal getPenaliteRetard() { return penaliteRetard; }
    public void setPenaliteRetard(BigDecimal penaliteRetard) { this.penaliteRetard = penaliteRetard; }
}