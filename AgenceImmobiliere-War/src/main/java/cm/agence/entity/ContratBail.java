package cm.agence.entity;

import cm.agence.enums.StatutContrat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContratBail {

    private Long           id;
    private BienImmobilier bien;
    private Locataire      locataire;
    private LocalDate      dateDebut;
    private LocalDate      dateFin;
    private BigDecimal     loyerMensuelFcfa;
    private Integer        jourEcheance = 5;
    private StatutContrat  statut       = StatutContrat.ACTIF;

    private List<PaiementLoyer> paiements = new ArrayList<>();

    public Long getId()                              { return id; }
    public void setId(Long id)                       { this.id = id; }
    public BienImmobilier getBien()                  { return bien; }
    public void setBien(BienImmobilier bien)         { this.bien = bien; }
    public Locataire getLocataire()                  { return locataire; }
    public void setLocataire(Locataire locataire)    { this.locataire = locataire; }
    public LocalDate getDateDebut()                  { return dateDebut; }
    public void setDateDebut(LocalDate d)            { this.dateDebut = d; }
    public LocalDate getDateFin()                    { return dateFin; }
    public void setDateFin(LocalDate d)              { this.dateFin = d; }
    public BigDecimal getLoyerMensuelFcfa()          { return loyerMensuelFcfa; }
    public void setLoyerMensuelFcfa(BigDecimal l)    { this.loyerMensuelFcfa = l; }
    public Integer getJourEcheance()                 { return jourEcheance; }
    public void setJourEcheance(Integer j)           { this.jourEcheance = j; }
    public StatutContrat getStatut()                 { return statut; }
    public void setStatut(StatutContrat s)           { this.statut = s; }
    public List<PaiementLoyer> getPaiements()        { return paiements; }
    public void setPaiements(List<PaiementLoyer> p)  { this.paiements = p; }
}
