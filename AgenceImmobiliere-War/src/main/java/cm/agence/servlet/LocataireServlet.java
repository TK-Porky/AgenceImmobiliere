package cm.agence.servlet;

import cm.agence.dao.LocataireDAO;
import cm.agence.entity.Locataire;
import cm.agence.util.CsvExporter;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/servlet/locataires")
public class LocataireServlet extends HttpServlet {

    @EJB private LocataireDAO locataireDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportLocataires(locataireDAO.findAll(), resp);
            return;
        }
        
        if ("edit".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                req.setAttribute("locataire", locataireDAO.findById(Long.parseLong(idStr)));
            }
            req.getRequestDispatcher("/views/locataires/form.jsp").forward(req, resp);
            return;
        }

        if ("new".equals(action)) {
            req.setAttribute("locataire", new Locataire());
            req.getRequestDispatcher("/views/locataires/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("locataires", locataireDAO.findAll());
        req.getRequestDispatcher("/views/locataires/list.jsp").forward(req, resp);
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
                    locataireDAO.delete(Long.parseLong(idStr));
                    resp.sendRedirect(req.getContextPath() + "/servlet/locataires?success=deleted");
                } catch (Exception e) {
                    resp.sendRedirect(req.getContextPath() + "/servlet/locataires?error=constraint");
                }
            }
            return;
        }

        // --- AJOUT / MODIFICATION ---
        String idStr = req.getParameter("id");
        Locataire l = (idStr == null || idStr.isEmpty()) ? new Locataire() : locataireDAO.findById(Long.parseLong(idStr));
        
        l.setNom(req.getParameter("nom"));
        l.setPrenom(req.getParameter("prenom"));
        l.setEmail(req.getParameter("email"));
        l.setTelephone(req.getParameter("telephone"));
        l.setNumPiece(req.getParameter("numPiece"));
        l.setProfession(req.getParameter("profession"));
        
        String caution = req.getParameter("cautionVersee");
        if (caution != null && !caution.isEmpty()) {
            l.setCautionVersee(new BigDecimal(caution));
        }

        try {
            if (l.getId() == null) {
                locataireDAO.save(l);
            } else {
                locataireDAO.update(l);
            }
            resp.sendRedirect(req.getContextPath() + "/servlet/locataires?success=1");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/servlet/locataires?error=save");
        }
    }
}
