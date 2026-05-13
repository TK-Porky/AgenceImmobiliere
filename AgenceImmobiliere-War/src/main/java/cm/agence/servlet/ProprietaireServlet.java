package cm.agence.servlet;

import cm.agence.dao.ProprietaireDAO;
import cm.agence.entity.Proprietaire;
import cm.agence.util.CsvExporter;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/servlet/proprietaires")
public class ProprietaireServlet extends HttpServlet {

    @EJB private ProprietaireDAO proprietaireDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportProprietaires(proprietaireDAO.findAllWithBiens(), resp);
            return;
        }
        
        if ("edit".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                req.setAttribute("proprietaire", proprietaireDAO.findById(Long.parseLong(idStr)));
            }
            req.getRequestDispatcher("/views/proprietaires/form.jsp").forward(req, resp);
            return;
        }

        if ("new".equals(action)) {
            req.setAttribute("proprietaire", new Proprietaire());
            req.getRequestDispatcher("/views/proprietaires/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("proprietaires", proprietaireDAO.findAll());
        req.getRequestDispatcher("/views/proprietaires/list.jsp").forward(req, resp);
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
                    proprietaireDAO.delete(Long.parseLong(idStr));
                    resp.sendRedirect(req.getContextPath() + "/servlet/proprietaires?success=deleted");
                } catch (Exception e) {
                    // Erreur typique : Violation de contrainte d'intégrité (biens liés)
                    resp.sendRedirect(req.getContextPath() + "/servlet/proprietaires?error=constraint");
                }
            }
            return;
        }

        // --- AJOUT / MODIFICATION ---
        String idStr = req.getParameter("id");
        Proprietaire p = (idStr == null || idStr.isEmpty()) ? new Proprietaire() : proprietaireDAO.findById(Long.parseLong(idStr));
        
        p.setNom(req.getParameter("nom"));
        p.setPrenom(req.getParameter("prenom"));
        p.setEmail(req.getParameter("email"));
        p.setTelephone(req.getParameter("telephone"));
        p.setNumPiece(req.getParameter("numPiece"));
        p.setAdresse(req.getParameter("adresse"));

        try {
            if (p.getId() == null) {
                proprietaireDAO.save(p);
            } else {
                proprietaireDAO.update(p);
            }
            resp.sendRedirect(req.getContextPath() + "/servlet/proprietaires?success=1");
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/servlet/proprietaires?error=save");
        }
    }
}
