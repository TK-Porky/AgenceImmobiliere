package cm.agence.entity;

import cm.agence.enums.ModePaiement;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PaiementLoyer {

    private Long         id;
    private ContratBail  contrat;
    private String       moisConcerne;
    private BigDecimal   montantPaye;
    private LocalDate    datePaiement = LocalDate.now();
    private ModePaiement mode;
    private String       numeroQuittance;
    private BigDecimal   penaliteRetard = BigDecimal.ZERO;

    public Long getId()                             { return id; }
    public void setId(Long id)                      { this.id = id; }
    public ContratBail getContrat()                 { return contrat; }
    public void setContrat(ContratBail contrat)     { this.contrat = contrat; }
    public String getMoisConcerne()                 { return moisConcerne; }
    public void setMoisConcerne(String m)           { this.moisConcerne = m; }
    public BigDecimal getMontantPaye()              { return montantPaye; }
    public void setMontantPaye(BigDecimal m)        { this.montantPaye = m; }
    public LocalDate getDatePaiement()              { return datePaiement; }
    public void setDatePaiement(LocalDate d)        { this.datePaiement = d; }
    public ModePaiement getMode()                   { return mode; }
    public void setMode(ModePaiement mode)          { this.mode = mode; }
    public String getNumeroQuittance()              { return numeroQuittance; }
    public void setNumeroQuittance(String n)        { this.numeroQuittance = n; }
    public BigDecimal getPenaliteRetard()           { return penaliteRetard; }
    public void setPenaliteRetard(BigDecimal p)     { this.penaliteRetard = p; }
}
