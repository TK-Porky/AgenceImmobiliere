package cm.agence.service;

import cm.agence.dao.ProprietaireDAO;
import cm.agence.entity.Proprietaire;

import java.util.List;

public class ProprietaireService {
    private ProprietaireDAO proprietaireDAO = new ProprietaireDAO();

    public void creerProprietaire(Proprietaire p) {
        proprietaireDAO.save(p);
    }

    public List<Proprietaire> listerProprietaires() {
        return proprietaireDAO.findAll();
    }

    public Proprietaire trouverParId(Long id) {
        return proprietaireDAO.findById(id);
    }
}
