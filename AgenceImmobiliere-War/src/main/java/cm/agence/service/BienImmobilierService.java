package cm.agence.service;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.entity.BienImmobilier;

import java.util.List;

public class BienImmobilierService {
    private BienImmobilierDAO bienDAO = new BienImmobilierDAO();

    public void ajouterBien(BienImmobilier b) {
        bienDAO.save(b);
    }

    public List<BienImmobilier> listerBiens() {
        return bienDAO.findAll();
    }
}
