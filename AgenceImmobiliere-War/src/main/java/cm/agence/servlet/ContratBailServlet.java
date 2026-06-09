package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.service.ContratBailService;
import cm.agence.entity.BienImmobilier;
import cm.agence.entity.ContratBail;
import cm.agence.enums.StatutBien;
import cm.agence.enums.StatutContrat;
import cm.agence.util.CsvExporter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContratBailServlet extends HttpServlet {

    private ContratBailService contratService;
    private LocataireDAO locataireDAO;
    private BienImmobilierDAO bienDAO;

    @Override
    public void init() throws jakarta.servlet.ServletException {
        contratService  = new ContratBailService();
        locataireDAO    = new LocataireDAO();
        bienDAO         = new BienImmobilierDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportContrats(contratService.listerContrats(), resp);
            return;
        }
        
        if ("new".equals(action) || "edit".equals(action)) {
            ContratBail contrat;
            if ("edit".equals(action)) {
                String idStr = req.getParameter("id");
                contrat = (idStr != null && !idStr.isEmpty()) ? contratService.trouverParId(Long.parseLong(idStr)) : null;
                req.setAttribute("contrat", contrat);
            } else {
                contrat = new ContratBail();
                req.setAttribute("contrat", contrat);
            }
            
            req.setAttribute("locataires", locataireDAO.findAll());
            
            List<BienImmobilier> dispos = new ArrayList<>(bienDAO.findByStatut(StatutBien.DISPONIBLE));
            
            if (contrat != null && contrat.getBien() != null) {
                boolean alreadyIn = dispos.stream().anyMatch(b -> b.getId().equals(contrat.getBien().getId()));
                if (!alreadyIn) {
                    dispos.add(0, contrat.getBien());
                }
            }
            
            req.setAttribute("biensDisponibles", dispos);
            req.getRequestDispatcher("/WEB-INF/views/contrats/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("contrats", contratService.listerContrats());
        req.getRequestDispatcher("/WEB-INF/views/contrats/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    contratService.supprimerContrat(Long.parseLong(idStr));
                    resp.sendRedirect(req.getContextPath() + "/servlet/contrats?success=deleted");
                } catch (Exception e) {
                    resp.sendRedirect(req.getContextPath() + "/servlet/contrats?error=constraint");
                }
            }
            return;
        }

        try {
            String idStr = req.getParameter("id");
            Long id = (idStr == null || idStr.isEmpty()) ? null : Long.parseLong(idStr);
            
            LocalDate dateDebut = LocalDate.parse(req.getParameter("dateDebut"));
            String dateFinStr = req.getParameter("dateFin");
            LocalDate dateFin = (dateFinStr != null && !dateFinStr.isEmpty()) ? LocalDate.parse(dateFinStr) : null;
            
            BigDecimal loyer = new BigDecimal(req.getParameter("loyerMensuelFcfa"));
            
            String jourEchStr = req.getParameter("jourEcheance");
            Integer jourEch = (jourEchStr != null && !jourEchStr.isEmpty()) ? Integer.parseInt(jourEchStr) : 5;

            String statutStr = req.getParameter("statut");
            if (statutStr == null || statutStr.isEmpty()) statutStr = "ACTIF";
            
            Long locId = Long.parseLong(req.getParameter("locataireId"));
            Long bienId = Long.parseLong(req.getParameter("bienId"));

            contratService.enregistrerContrat(id, dateDebut, dateFin, loyer, jourEch, statutStr, locId, bienId);

            resp.sendRedirect(req.getContextPath() + "/servlet/contrats?success=1");
            
        } catch (Exception e) {
            e.printStackTrace(); // Pour le debug
            resp.sendRedirect(req.getContextPath() + "/servlet/contrats?action=new&error=1");
        }
    }
}
