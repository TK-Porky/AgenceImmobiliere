package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ProprietaireDAO;
import cm.agence.entity.BienImmobilier;
import cm.agence.enums.StatutBien;
import cm.agence.enums.TypeBien;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/servlet/biens")
public class BienImmobilierServlet extends HttpServlet {

    @EJB private BienImmobilierDAO bienDAO;
    @EJB private ProprietaireDAO proprietaireDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        
        if ("new".equals(action) || "edit".equals(action)) {
            if ("edit".equals(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                req.setAttribute("bien", bienDAO.findById(id));
            }
            req.setAttribute("proprietaires", proprietaireDAO.findAll());
            req.setAttribute("types", TypeBien.values());
            req.setAttribute("statuts", StatutBien.values());
            req.getRequestDispatcher("/views/biens/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("biens", bienDAO.findAll());
        req.getRequestDispatcher("/views/biens/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        BienImmobilier b = (idStr == null || idStr.isEmpty()) ? new BienImmobilier() : bienDAO.findById(Long.parseLong(idStr));
        
        b.setAdresse(req.getParameter("adresse"));
        b.setLoyerMensuelFcfa(new BigDecimal(req.getParameter("prixMensuel")));
        b.setTypeBien(TypeBien.valueOf(req.getParameter("type")));
        b.setStatut(StatutBien.valueOf(req.getParameter("statut")));
        b.setDescription(req.getParameter("libelle")); // Map libelle to description for now
        
        Long proprietaireId = Long.parseLong(req.getParameter("proprietaireId"));
        b.setProprietaire(proprietaireDAO.findById(proprietaireId));

        if (b.getId() == null) {
            b.setReference(bienDAO.generateReference());
            bienDAO.save(b);
        } else {
            bienDAO.update(b);
        }

        resp.sendRedirect(req.getContextPath() + "/servlet/biens?success=1");
    }
}
