package cm.agence.servlet;

import cm.agence.entity.PaiementLoyer;
import cm.agence.enums.ModePaiement;
import cm.agence.service.PaiementLoyerService;
import cm.agence.util.CsvExporter;
import cm.agence.util.QuittanceGenerator;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

public class PaiementLoyerServlet extends HttpServlet {

    private PaiementLoyerService paiementService;

    @Override
    public void init() throws ServletException {
        paiementService = new PaiementLoyerService();
    }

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
            req.getRequestDispatcher("/WEB-INF/views/paiements/form.jsp").forward(req, resp);
            return;
        }
        if ("quittance".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr == null || idStr.isEmpty()) { resp.sendError(400); return; }
            PaiementLoyer p = paiementService.trouverParId(Long.parseLong(idStr));
            if (p == null) { resp.sendError(404); return; }
            try {
                byte[] pdf = QuittanceGenerator.genererQuittance(p);
                resp.setContentType("application/pdf");
                resp.setHeader("Content-Disposition",
                        "inline; filename=\"quittance-" + p.getNumeroQuittance() + ".pdf\"");
                resp.getOutputStream().write(pdf);
            } catch (Exception e) { resp.sendError(500, "Erreur PDF"); }
            return;
        }
        req.setAttribute("paiements", paiementService.listerTousLesPaiements());
        req.getRequestDispatcher("/WEB-INF/views/paiements/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Long contratId = Long.parseLong(req.getParameter("contratId"));
            String mois = req.getParameter("moisConcerne");
            BigDecimal montant = new BigDecimal(req.getParameter("montantPaye"));
            String penStr = req.getParameter("penaliteRetard");
            BigDecimal penalite = (penStr != null && !penStr.isEmpty())
                    ? new BigDecimal(penStr) : BigDecimal.ZERO;
            ModePaiement mode = ModePaiement.valueOf(req.getParameter("mode"));
            paiementService.enregistrerPaiement(contratId, mois, montant, penalite, mode);
            resp.sendRedirect(req.getContextPath() + "/servlet/paiements?success=1");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("contratsActifs", paiementService.listerContratsActifs());
            req.getRequestDispatcher("/WEB-INF/views/paiements/form.jsp").forward(req, resp);
        }
    }
}
