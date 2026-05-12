package cm.agence.service;

import cm.agence.dao.ContratBailDAO;
import cm.agence.entity.ContratBail;

import java.util.List;

public class ContratBailService {
    private ContratBailDAO contratDAO = new ContratBailDAO();

    public void signerContrat(ContratBail c) {
        contratDAO.save(c);
    }

    public List<ContratBail> listerContrats() {
        return contratDAO.findAll();
    }
}
