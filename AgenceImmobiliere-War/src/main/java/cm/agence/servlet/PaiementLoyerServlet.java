package cm.agence.servlet;

import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.PaiementLoyerDAO;
import cm.agence.entity.ContratBail;
import cm.agence.entity.PaiementLoyer;
import cm.agence.enums.ModePaiement;
import cm.agence.util.CsvExporter;
import cm.agence.util.QuittanceGenerator;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/servlet/paiements")
public class PaiementLoyerServlet extends HttpServlet {

    @EJB private PaiementLoyerDAO paiementDAO;
    @EJB private ContratBailDAO   contratDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportPaiements(paiementDAO.findAll(), resp);
            return;
        }

        if ("quittance".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr == null || idStr.isEmpty()) {
                resp.sendError(400, "ID manquant");
                return;
            }
            PaiementLoyer p = paiementDAO.findByIdWithDetails(Long.parseLong(idStr));
            try {
                if (p == null) {
                    resp.sendError(404, "Paiement non trouvé");
                    return;
                }
                byte[] pdf = QuittanceGenerator.genererQuittance(p);
                resp.setContentType("application/pdf");
                resp.setHeader("Content-Disposition",
                    "inline; filename=\"quittance-" + p.getNumeroQuittance() + ".pdf\"");
                resp.getOutputStream().write(pdf);
            } catch (Exception e) {
                resp.sendError(500, "Erreur génération PDF");
            }
            return;
        }

        // Liste des paiements
        req.setAttribute("paiements", paiementDAO.findAll());
        req.getRequestDispatcher("/views/paiements/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String contratIdStr = req.getParameter("contratId");
        if (contratIdStr == null || contratIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/servlet/paiements?error=no_contrat");
            return;
        }
        Long contratId   = Long.parseLong(contratIdStr);
        String mois      = req.getParameter("moisConcerne");
        BigDecimal montant = new BigDecimal(req.getParameter("montantPaye"));
        ModePaiement mode = ModePaiement.valueOf(req.getParameter("mode"));

        ContratBail contrat = contratDAO.findById(contratId);

        if (paiementDAO.isPaiementExiste(contratId, mois)) {
            resp.sendRedirect(req.getContextPath() +
                "/servlet/paiements?error=existe&mois=" + mois);
            return;
        }

        PaiementLoyer p = new PaiementLoyer();
        p.setContrat(contrat);
        p.setMoisConcerne(mois);
        p.setMontantPaye(montant);
        p.setMode(mode);
        p.setNumeroQuittance(paiementDAO.generateNumeroQuittance(mois));
        paiementDAO.save(p);

        // PRG → redirect
        resp.sendRedirect(req.getContextPath() + "/servlet/paiements?success=1");
    }
}