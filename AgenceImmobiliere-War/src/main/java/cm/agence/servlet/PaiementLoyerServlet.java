package cm.agence.servlet;

import cm.agence.entity.PaiementLoyer;
import cm.agence.enums.ModePaiement;
import cm.agence.service.PaiementLoyerService;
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

    @EJB private PaiementLoyerService paiementService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportPaiements(paiementService.listerTousLesPaiements(), resp);
            return;
        }

        if ("new".equals(action)) {
            req.setAttribute("contratsActifs", paiementService.listerContratsActifs());
            req.getRequestDispatcher("/views/paiements/form.jsp").forward(req, resp);
            return;
        }

        if ("quittance".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr == null || idStr.isEmpty()) {
                resp.sendError(400, "ID manquant");
                return;
            }
            PaiementLoyer p = paiementService.trouverParId(Long.parseLong(idStr));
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

        req.setAttribute("paiements", paiementService.listerTousLesPaiements());
        req.getRequestDispatcher("/views/paiements/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        try {
            String contratIdStr = req.getParameter("contratId");
            if (contratIdStr == null || contratIdStr.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/servlet/paiements?action=new&error=no_contrat");
                return;
            }
            
            Long contratId = Long.parseLong(contratIdStr);
            String mois = req.getParameter("moisConcerne");
            BigDecimal montant = new BigDecimal(req.getParameter("montantPaye"));
            
            String penaliteStr = req.getParameter("penaliteRetard");
            BigDecimal penalite = (penaliteStr != null && !penaliteStr.isEmpty()) ? new BigDecimal(penaliteStr) : BigDecimal.ZERO;
            
            ModePaiement mode = ModePaiement.valueOf(req.getParameter("mode"));

            paiementService.enregistrerPaiement(contratId, mois, montant, penalite, mode);

            resp.sendRedirect(req.getContextPath() + "/servlet/paiements?success=1");
            
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = e.getMessage() != null ? e.getMessage() : "Erreur lors de l'enregistrement";
            // On redirige vers le formulaire en passant l'erreur
            req.setAttribute("error", errorMsg);
            req.setAttribute("contratsActifs", paiementService.listerContratsActifs());
            req.getRequestDispatcher("/views/paiements/form.jsp").forward(req, resp);
        }
    }
}
