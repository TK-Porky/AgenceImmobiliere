package cm.agence.service;

import cm.agence.dao.PaiementLoyerDAO;
import cm.agence.entity.PaiementLoyer;

import java.util.List;

public class PaiementLoyerService {
    private PaiementLoyerDAO paiementDAO = new PaiementLoyerDAO();

    public void encaisserLoyer(PaiementLoyer p) {
        paiementDAO.save(p);
    }

    public List<PaiementLoyer> listerPaiements() {
        return paiementDAO.findAll();
    }
}
