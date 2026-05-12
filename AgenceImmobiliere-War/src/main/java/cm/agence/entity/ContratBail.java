package cm.agence.entity;

import cm.agence.enums.StatutContrat;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contrat_bail")
public class ContratBail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id", nullable = false)
    private BienImmobilier bien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locataire_id", nullable = false)
    private Locataire locataire;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin; // NULL = durée indéterminée

    @Column(name = "loyer_mensuel_fcfa", nullable = false, precision = 10, scale = 2)
    private BigDecimal loyerMensuelFcfa;

    @Column(name = "jour_echeance")
    private Integer jourEcheance = 5;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('ACTIF','RESILIE','EXPIRE') DEFAULT 'ACTIF'")
    private StatutContrat statut = StatutContrat.ACTIF;

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PaiementLoyer> paiements = new ArrayList<>();

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BienImmobilier getBien() { return bien; }
    public void setBien(BienImmobilier bien) { this.bien = bien; }
    public Locataire getLocataire() { return locataire; }
    public void setLocataire(Locataire locataire) { this.locataire = locataire; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public BigDecimal getLoyerMensuelFcfa() { return loyerMensuelFcfa; }
    public void setLoyerMensuelFcfa(BigDecimal loyerMensuelFcfa) { this.loyerMensuelFcfa = loyerMensuelFcfa; }
    public Integer getJourEcheance() { return jourEcheance; }
    public void setJourEcheance(Integer jourEcheance) { this.jourEcheance = jourEcheance; }
    public StatutContrat getStatut() { return statut; }
    public void setStatut(StatutContrat statut) { this.statut = statut; }
    public List<PaiementLoyer> getPaiements() { return paiements; }
    public void setPaiements(List<PaiementLoyer> paiements) { this.paiements = paiements; }
}