package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.entity.ContratBail;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;
import cm.agence.util.CsvExporter;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet("/servlet/contrats")
public class ContratBailServlet extends HttpServlet {

    @EJB private ContratBailDAO contratDAO;
    @EJB private LocataireDAO locataireDAO;
    @EJB private BienImmobilierDAO bienDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportContrats(contratDAO.findAll(), resp);
            return;
        }
        
        if ("new".equals(action) || "edit".equals(action)) {
            if ("edit".equals(action)) {
                String idStr = req.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    req.setAttribute("contrat", contratDAO.findById(Long.parseLong(idStr)));
                }
            } else {
                req.setAttribute("contrat", new ContratBail());
            }
            req.setAttribute("locataires", locataireDAO.findAll());
            req.setAttribute("biensDisponibles", bienDAO.findByStatut(StatutBien.DISPONIBLE));
            req.getRequestDispatcher("/views/contrats/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("contrats", contratDAO.findAll());
        req.getRequestDispatcher("/views/contrats/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String action = req.getParameter("action");

        // --- GESTION DE LA SUPPRESSION ---
        if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    contratDAO.delete(Long.parseLong(idStr));
                    resp.sendRedirect(req.getContextPath() + "/servlet/contrats?success=deleted");
                } catch (Exception e) {
                    resp.sendRedirect(req.getContextPath() + "/servlet/contrats?error=constraint");
                }
            }
            return;
        }

        // --- AJOUT / MODIFICATION ---
        String idStr = req.getParameter("id");
        ContratBail c = (idStr == null || idStr.isEmpty()) ? new ContratBail() : contratDAO.findById(Long.parseLong(idStr));
        
        try {
            c.setDateDebut(LocalDate.parse(req.getParameter("dateDebut")));
            String dateFin = req.getParameter("dateFin");
            if (dateFin != null && !dateFin.isEmpty()) {
                c.setDateFin(LocalDate.parse(dateFin));
            } else {
                c.setDateFin(null);
            }
            
            String loyerStr = req.getParameter("loyerMensuelFcfa");
            if (loyerStr != null && !loyerStr.isEmpty()) {
                c.setLoyerMensuelFcfa(new BigDecimal(loyerStr));
            }

            String jourEchStr = req.getParameter("jourEcheance");
            if (jourEchStr != null && !jourEchStr.isEmpty()) {
                c.setJourEcheance(Integer.parseInt(jourEchStr));
            }

            String statutStr = req.getParameter("statut");
            if (statutStr != null && !statutStr.isEmpty()) {
                c.setStatut(StatutContrat.valueOf(statutStr));
            } else {
                c.setStatut(StatutContrat.ACTIF);
            }
            
            String locIdStr = req.getParameter("locataireId");
            String bienIdStr = req.getParameter("bienId");
            
            if (locIdStr != null && !locIdStr.isEmpty()) {
                c.setLocataire(locataireDAO.findById(Long.parseLong(locIdStr)));
            }
            
            if (bienIdStr != null && !bienIdStr.isEmpty()) {
                c.setBien(bienDAO.findById(Long.parseLong(bienIdStr)));
                
                if (c.getId() == null) {
                    c.getBien().setStatut(StatutBien.LOUE);
                    bienDAO.update(c.getBien());
                }
            }

            if (c.getId() == null) {
                contratDAO.save(c);
            } else {
                contratDAO.update(c);
            }

            resp.sendRedirect(req.getContextPath() + "/servlet/contrats?success=1");
            
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/servlet/contrats?action=new&error=1");
        }
    }
}
