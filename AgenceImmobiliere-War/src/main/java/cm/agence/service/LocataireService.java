package cm.agence.service;

import cm.agence.dao.LocataireDAO;
import cm.agence.entity.Locataire;

import java.util.List;

public class LocataireService {
    private LocataireDAO locataireDAO = new LocataireDAO();

    public void inscrireLocataire(Locataire l) {
        locataireDAO.save(l);
    }

    public List<Locataire> listerLocataires() {
        return locataireDAO.findAll();
    }
}
