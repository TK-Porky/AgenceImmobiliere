package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.PaiementLoyerDAO;
import cm.agence.enums.StatutBien;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DashboardServlet extends HttpServlet {

    private BienImmobilierDAO bienDAO;
    private ContratBailDAO    contratDAO;
    private PaiementLoyerDAO  paiementDAO;

    @Override
    public void init() throws ServletException {
        bienDAO     = new BienImmobilierDAO();
        contratDAO  = new ContratBailDAO();
        paiementDAO = new PaiementLoyerDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long totalBiens = bienDAO.countByStatut(null);
        long biensLoues = bienDAO.countByStatut(StatutBien.LOUE);
        double taux = totalBiens > 0 ? (double) biensLoues / totalBiens * 100 : 0;

        req.setAttribute("totalBiens",       totalBiens);
        req.setAttribute("biensLoues",       biensLoues);
        req.setAttribute("tauxOccupation",   String.format("%.1f", taux));
        req.setAttribute("loyersMois",       "0");
        req.setAttribute("contratsExpirants", contratDAO.findExpirantDans(30));
        req.setAttribute("derniersPaiements", paiementDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
