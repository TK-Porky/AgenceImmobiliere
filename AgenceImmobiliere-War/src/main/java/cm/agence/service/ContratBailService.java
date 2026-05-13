package cm.agence.service;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.entity.BienImmobilier;
import cm.agence.entity.ContratBail;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Stateless
public class ContratBailService {

    @EJB private ContratBailDAO contratDAO;
    @EJB private LocataireDAO locataireDAO;
    @EJB private BienImmobilierDAO bienDAO;

    public List<ContratBail> listerContrats() {
        return contratDAO.findAll();
    }

    public ContratBail trouverParId(Long id) {
        return contratDAO.findById(id);
    }

    @Transactional
    public void enregistrerContrat(Long id, LocalDate dateDebut, LocalDate dateFin, 
                                 BigDecimal loyer, Integer jourEch, String statutStr, 
                                 Long locId, Long bienId) {
        
        ContratBail c;
        if (id == null) {
            c = new ContratBail();
        } else {
            c = contratDAO.findById(id);
            if (c == null) throw new RuntimeException("Contrat non trouvé");
        }

        c.setDateDebut(dateDebut);
        c.setDateFin(dateFin);
        c.setLoyerMensuelFcfa(loyer);
        c.setJourEcheance(jourEch);
        
        StatutContrat nouveauStatut = StatutContrat.valueOf(statutStr);
        StatutContrat ancienStatut = c.getStatut();
        c.setStatut(nouveauStatut);

        // Gestion du locataire
        if (locId != null) {
            c.setLocataire(locataireDAO.findById(locId));
        }

        // Gestion du bien
        if (bienId != null) {
            BienImmobilier ancienBien = c.getBien();
            BienImmobilier nouveauBien = bienDAO.findById(bienId);
            
            // Si le bien a changé, on libère l'ancien
            if (ancienBien != null && !ancienBien.getId().equals(bienId)) {
                ancienBien.setStatut(StatutBien.DISPONIBLE);
                bienDAO.update(ancienBien);
            }
            
            c.setBien(nouveauBien);
            
            // Si le contrat est ACTIF, on marque le nouveau bien comme LOUE
            if (nouveauStatut == StatutContrat.ACTIF) {
                nouveauBien.setStatut(StatutBien.LOUE);
                bienDAO.update(nouveauBien);
            }
        }

        // Si on résilie ou expire, on libère le bien actuel
        if (nouveauStatut == StatutContrat.RESILIE || nouveauStatut == StatutContrat.EXPIRE) {
            if (c.getBien() != null) {
                c.getBien().setStatut(StatutBien.DISPONIBLE);
                bienDAO.update(c.getBien());
            }
        }

        if (c.getId() == null) {
            contratDAO.save(c);
        } else {
            contratDAO.update(c);
        }
    }

    @Transactional
    public void supprimerContrat(Long id) {
        ContratBail c = contratDAO.findById(id);
        if (c != null) {
            // Libérer le bien avant de supprimer le contrat
            if (c.getBien() != null) {
                c.getBien().setStatut(StatutBien.DISPONIBLE);
                bienDAO.update(c.getBien());
            }
            contratDAO.delete(id);
        }
    }
}
