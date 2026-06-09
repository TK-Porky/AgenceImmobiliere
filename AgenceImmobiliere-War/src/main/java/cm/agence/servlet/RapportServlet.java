package cm.agence.servlet;

import cm.agence.dao.*;
import cm.agence.entity.*;
import cm.agence.enums.StatutBien;
import cm.agence.util.CsvExporter;
import cm.agence.util.RapportPdfGenerator;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

public class RapportServlet extends HttpServlet {

    private BienImmobilierDAO  bienDAO;

    @Override
    public void init() throws jakarta.servlet.ServletException {
        bienDAO         = new BienImmobilierDAO();
        contratDAO      = new ContratBailDAO();
        paiementDAO     = new PaiementLoyerDAO();
        proprietaireDAO = new ProprietaireDAO();
        locataireDAO    = new LocataireDAO();
    }
    private ContratBailDAO     contratDAO;
    private PaiementLoyerDAO   paiementDAO;
    private ProprietaireDAO    proprietaireDAO;
    private LocataireDAO       locataireDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        String export = req.getParameter("export");
        String type   = req.getParameter("type");

        // Harmonisation : action ou type peut être utilisé
        String targetType = (type != null) ? type : action;
        boolean isPdf = "pdf".equals(export) || (action != null && action.endsWith("Pdf"));

        // ── Quittance PDF ──────────────────────────────────────
        if ("quittance".equals(targetType) && isPdf) {
            Long id = parseLong(req.getParameter("id"));
            PaiementLoyer p = paiementDAO.findByIdWithDetails(id);
            if (p == null) { resp.sendError(404, "Paiement non trouvé"); return; }
            try {
                sendPdf(resp, RapportPdfGenerator.genererQuittance(p),
                        "quittance-" + p.getNumeroQuittance() + ".pdf");
            } catch (Exception e) {
                resp.sendError(500, "Erreur PDF : " + e.getMessage());
            }
            return;
        }

        // ── Contrat de bail PDF ────────────────────────────────
        if ("contrat".equals(targetType) && isPdf) {
            Long id = parseLong(req.getParameter("id"));
            ContratBail c = contratDAO.findByIdWithDetails(id);
            if (c == null) { resp.sendError(404, "Contrat non trouvé"); return; }
            try {
                sendPdf(resp, RapportPdfGenerator.genererContratBail(c),
                        "contrat-bail-" + c.getId() + ".pdf");
            } catch (Exception e) {
                resp.sendError(500, "Erreur PDF : " + e.getMessage());
            }
            return;
        }

        // ── Rapport occupation (page + exports) ────────────────
        if ("occupation".equals(targetType)) {
            handleOccupation(req, resp, export);
            return;
        }

        // ── Rapport loyers mensuels (page + exports) ───────────
        if ("loyers".equals(targetType)) {
            handleLoyers(req, resp, export);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    private void handleOccupation(HttpServletRequest req,
                                   HttpServletResponse resp,
                                   String export)
            throws ServletException, IOException {

        String statutParam   = req.getParameter("statut");
        String typeBienParam = req.getParameter("typeBien");

        StatutBien filtreStatut = (statutParam != null && !statutParam.isBlank())
            ? StatutBien.valueOf(statutParam) : null;

        List<BienImmobilier> biens = bienDAO.findAllForOccupationReport(filtreStatut);
        if (typeBienParam != null && !typeBienParam.isBlank()) {
            biens = biens.stream()
                    .filter(b -> b.getTypeBien() != null && b.getTypeBien().name().equals(typeBienParam))
                    .toList();
        }

        List<BienImmobilier> tous = bienDAO.findAll();
        long total       = tous.size();
        long loues       = tous.stream().filter(b -> b.getStatut() == StatutBien.LOUE).count();
        long disponibles = tous.stream().filter(b -> b.getStatut() == StatutBien.DISPONIBLE).count();
        long aVendre     = tous.stream().filter(b -> b.getStatut() == StatutBien.A_VENDRE).count();
        long enTravaux   = tous.stream().filter(b -> b.getStatut() == StatutBien.EN_TRAVAUX).count();
        long taux        = total > 0 ? (loues * 100 / total) : 0;

        if ("csv".equals(export)) {
            CsvExporter.exportOccupation(biens, resp);
            return;
        }

        if ("pdf".equals(export)) {
            try {
                byte[] pdf = RapportPdfGenerator.genererRapportOccupation(
                        biens, total, loues, disponibles, aVendre, enTravaux);
                sendPdf(resp, pdf, "rapport-occupation.pdf");
            } catch (Exception e) {
                resp.sendError(500, "Erreur génération PDF : " + e.getMessage());
            }
            return;
        }

        req.setAttribute("biens",            biens);
        req.setAttribute("totalBiens",        total);
        req.setAttribute("biensLoues",        loues);
        req.setAttribute("biensDisponibles",  disponibles);
        req.setAttribute("biensAVendre",      aVendre);
        req.setAttribute("biensEnTravaux",    enTravaux);
        req.setAttribute("tauxOccupation",    taux);
        req.getRequestDispatcher("/WEB-INF/views/rapports/occupation.jsp")
           .forward(req, resp);
    }

    private void handleLoyers(HttpServletRequest req,
                               HttpServletResponse resp,
                               String export)
            throws ServletException, IOException {

        String moisDebut = req.getParameter("moisDebut");
        String moisFin   = req.getParameter("moisFin");

        List<Object[]> rows = paiementDAO.findLoyersMensuel(moisDebut, moisFin);

        double totalCollecte = rows.stream()
                .mapToDouble(r -> r[2] != null ? ((Number)r[2]).doubleValue() : 0.0)
                .sum();
        double totalAttendu = rows.stream()
                .mapToDouble(r -> r[3] != null ? ((Number)r[3]).doubleValue() : 0.0)
                .sum();
        double taux = totalAttendu > 0
                ? Math.round(totalCollecte * 100.0 / totalAttendu) : 0;
        double reste = totalAttendu - totalCollecte;

        if ("csv".equals(export)) {
            CsvExporter.exportLoyersMensuel(rows, resp);
            return;
        }

        if ("pdf".equals(export)) {
            try {
                byte[] pdf = RapportPdfGenerator.genererRapportLoyers(
                        rows, totalCollecte, totalAttendu);
                sendPdf(resp, pdf, "rapport-loyers-mensuels.pdf");
            } catch (Exception e) {
                resp.sendError(500, "Erreur génération PDF : " + e.getMessage());
            }
            return;
        }

        req.setAttribute("loyersMensuel",   rows);
        req.setAttribute("totalCollecte",   String.format("%,.0f", totalCollecte).replace(",", " "));
        req.setAttribute("totalAttendu",    String.format("%,.0f", totalAttendu).replace(",", " "));
        req.setAttribute("tauxCollecte",    (long) taux);
        req.setAttribute("resteAPercevoir", String.format("%,.0f", Math.max(reste, 0)).replace(",", " "));
        req.getRequestDispatcher("/WEB-INF/views/rapports/loyers.jsp")
           .forward(req, resp);
    }

    private void sendPdf(HttpServletResponse resp, byte[] pdf, String filename)
            throws IOException {
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");
        resp.setContentLength(pdf.length);
        resp.getOutputStream().write(pdf);
    }

    private Long parseLong(String val) {
        try { return Long.parseLong(val); }
        catch (Exception e) { return null; }
    }
}
