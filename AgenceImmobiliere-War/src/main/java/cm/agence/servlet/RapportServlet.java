package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.enums.StatutBien;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/servlet/rapports")
public class RapportServlet extends HttpServlet {

    @EJB private BienImmobilierDAO bienDAO;
    @EJB private ContratBailDAO contratDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String type = req.getParameter("type");
        
        if ("occupation".equals(type)) {
            req.setAttribute("title", "Taux d'occupation détaillé");
            req.setAttribute("biens", bienDAO.findAll());
            req.getRequestDispatcher("/views/biens/list.jsp").forward(req, resp);
        } else if ("loyers".equals(type)) {
            req.setAttribute("title", "Rapport des loyers");
            req.setAttribute("contrats", contratDAO.findAll());
            req.getRequestDispatcher("/views/contrats/list.jsp").forward(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        }
    }
}
