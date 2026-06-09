package cm.agence.service;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.entity.BienImmobilier;
import cm.agence.entity.ContratBail;
import cm.agence.entity.Locataire;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ContratBailService {

    private final ContratBailDAO    contratDAO    = new ContratBailDAO();
    private final LocataireDAO      locataireDAO  = new LocataireDAO();
    private final BienImmobilierDAO bienDAO       = new BienImmobilierDAO();

    public List<ContratBail> listerContrats() { return contratDAO.findAll(); }

    public ContratBail trouverParId(Long id) { return contratDAO.findById(id); }

    public void enregistrerContrat(Long id, LocalDate dateDebut, LocalDate dateFin,
                                   BigDecimal loyer, Integer jourEch, String statutStr,
                                   Long locId, Long bienId) {

        StatutContrat nouveauStatut = StatutContrat.valueOf(statutStr);
        ContratBail c;
        Long ancienBienId = null;

        if (id == null) {
            c = new ContratBail();
        } else {
            c = contratDAO.findById(id);
            if (c == null) throw new RuntimeException("Contrat introuvable");
            if (c.getBien() != null) ancienBienId = c.getBien().getId();
        }

        c.setDateDebut(dateDebut);
        c.setDateFin(dateFin);
        c.setLoyerMensuelFcfa(loyer);
        c.setJourEcheance(jourEch != null ? jourEch : 5);
        c.setStatut(nouveauStatut);

        Locataire locataire = locataireDAO.findById(locId);
        if (locataire == null) throw new RuntimeException("Locataire introuvable");
        c.setLocataire(locataire);

        BienImmobilier bien = bienDAO.findById(bienId);
        if (bien == null) throw new RuntimeException("Bien introuvable");
        c.setBien(bien);

        if (ancienBienId != null && !ancienBienId.equals(bienId))
            bienDAO.updateStatut(ancienBienId, StatutBien.DISPONIBLE);

        if (nouveauStatut == StatutContrat.ACTIF)
            bienDAO.updateStatut(bienId, StatutBien.LOUE);
        else if (nouveauStatut == StatutContrat.RESILIE || nouveauStatut == StatutContrat.EXPIRE)
            bienDAO.updateStatut(bienId, StatutBien.DISPONIBLE);

        if (c.getId() == null) contratDAO.save(c);
        else contratDAO.update(c);
    }

    public void supprimerContrat(Long id) {
        ContratBail c = contratDAO.findById(id);
        if (c != null) {
            if (c.getBien() != null)
                bienDAO.updateStatut(c.getBien().getId(), StatutBien.DISPONIBLE);
            contratDAO.delete(id);
        }
    }
}
