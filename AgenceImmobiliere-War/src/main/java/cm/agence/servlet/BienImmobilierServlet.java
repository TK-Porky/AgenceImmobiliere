package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ProprietaireDAO;
import cm.agence.entity.BienImmobilier;
import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;
import cm.agence.util.CsvExporter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
    maxFileSize = 1024 * 1024 * 10,      // 10 MB
    maxRequestSize = 1024 * 1024 * 15    // 15 MB
)
public class BienImmobilierServlet extends HttpServlet {

    private BienImmobilierDAO bienDAO;
    private ProprietaireDAO proprietaireDAO;

    @Override
    public void init() throws jakarta.servlet.ServletException {
        bienDAO = new BienImmobilierDAO();
        proprietaireDAO = new ProprietaireDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportBiens(bienDAO.findAllWithProprietaire(), resp);
            return;
        }

        String action = req.getParameter("action");
        if ("new".equals(action) || "edit".equals(action)) {
            if ("edit".equals(action)) {
                String idStr = req.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    req.setAttribute("bien", bienDAO.findById(Long.parseLong(idStr)));
                }
            } else {
                req.setAttribute("bien", new BienImmobilier());
            }
            req.setAttribute("proprietaires", proprietaireDAO.findAll());
            req.setAttribute("types", TypeBien.values());
            req.setAttribute("statuts", StatutBien.values());
            req.getRequestDispatcher("/WEB-INF/views/biens/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("biens", bienDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/biens/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                bienDAO.delete(Long.parseLong(idStr));
            }
            resp.sendRedirect(req.getContextPath() + "/servlet/biens?success=deleted");
            return;
        }

        String idStr = req.getParameter("id");
        BienImmobilier b = (idStr == null || idStr.isEmpty()) ? new BienImmobilier() : bienDAO.findById(Long.parseLong(idStr));
        
        b.setAdresse(req.getParameter("adresse"));
        b.setQuartier(req.getParameter("quartier"));
        
        String superficieStr = req.getParameter("superficieM2");
        if (superficieStr != null && !superficieStr.isEmpty()) {
            try {
                b.setSuperficieM2(new BigDecimal(superficieStr));
            } catch (Exception e) {}
        }

        String loyerStr = req.getParameter("loyerMensuelFcfa");
        if (loyerStr != null && !loyerStr.isEmpty()) {
            try {
                b.setLoyerMensuelFcfa(new BigDecimal(loyerStr));
            } catch (Exception e) {}
        }

        String typeStr = req.getParameter("typeBien");
        if (typeStr != null && !typeStr.isEmpty()) {
            b.setTypeBien(TypeBien.valueOf(typeStr));
        }

        String statutStr = req.getParameter("statut");
        if (statutStr != null && !statutStr.isEmpty()) {
            b.setStatut(StatutBien.valueOf(statutStr));
        }
        
        b.setDescription(req.getParameter("description"));
        
        String proprietaireIdStr = req.getParameter("proprietaireId");
        if (proprietaireIdStr != null && !proprietaireIdStr.isEmpty()) {
            b.setProprietaire(proprietaireDAO.findById(Long.parseLong(proprietaireIdStr)));
        }

        // Gestion de la photo
        try {
            Part filePart = req.getPart("photo");
            if (filePart != null && filePart.getSize() > 0) {
                b.setPhotoFilename(filePart.getSubmittedFileName());
            }
        } catch (Exception e) {}

        if (b.getId() == null) {
            b.setReference(bienDAO.generateReference());
            bienDAO.save(b);
        } else {
            bienDAO.update(b);
        }

        resp.sendRedirect(req.getContextPath() + "/servlet/biens?success=1");
    }
}
