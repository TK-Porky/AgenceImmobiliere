package cm.agence.service;

import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.PaiementLoyerDAO;
import cm.agence.entity.ContratBail;
import cm.agence.entity.PaiementLoyer;
import cm.agence.enums.ModePaiement;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Stateless
public class PaiementLoyerService {

    @EJB private PaiementLoyerDAO paiementDAO;
    @EJB private ContratBailDAO contratDAO;

    public List<PaiementLoyer> listerTousLesPaiements() {
        return paiementDAO.findAll();
    }

    public List<ContratBail> listerContratsActifs() {
        return contratDAO.findActifs();
    }

    public PaiementLoyer trouverParId(Long id) {
        return paiementDAO.findByIdWithDetails(id);
    }

    @Transactional
    public void enregistrerPaiement(Long contratId, String mois, BigDecimal montant, BigDecimal penalite, ModePaiement mode) {
        if (paiementDAO.isPaiementExiste(contratId, mois)) {
            throw new RuntimeException("Un paiement existe déjà pour ce contrat et ce mois (" + mois + ")");
        }

        ContratBail contrat = contratDAO.findById(contratId);
        if (contrat == null) {
            throw new RuntimeException("Contrat non trouvé");
        }

        PaiementLoyer p = new PaiementLoyer();
        p.setContrat(contrat);
        p.setMoisConcerne(mois);
        p.setMontantPaye(montant);
        p.setPenaliteRetard(penalite != null ? penalite : BigDecimal.ZERO);
        p.setMode(mode);
        p.setNumeroQuittance(paiementDAO.generateNumeroQuittance(mois));
        
        paiementDAO.save(p);
    }
}
