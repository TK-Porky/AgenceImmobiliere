package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.dao.PaiementLoyerDAO;
import cm.agence.enums.StatutBien;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @EJB private BienImmobilierDAO bienDAO;
    @EJB private LocataireDAO locataireDAO;
    @EJB private ContratBailDAO contratDAO;
    @EJB private PaiementLoyerDAO paiementDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Collecte des statistiques
        long totalBiens = bienDAO.countByStatut(null); // Besoin d'une méthode countAll ou adapter
        long biensLoues = bienDAO.countByStatut(StatutBien.LOUE);
        
        // Calcul du taux d'occupation
        double taux = totalBiens > 0 ? (double) biensLoues / totalBiens * 100 : 0;
        
        // Mocking some data for now if DAO methods are missing or pending
        req.setAttribute("totalBiens", totalBiens);
        req.setAttribute("biensLoues", biensLoues);
        req.setAttribute("tauxOccupation", String.format("%.1f", taux));
        req.setAttribute("loyersMois", "0"); // À calculer via paiementDAO
        
        req.setAttribute("contratsExpirants", new ArrayList<>()); // À peupler via contratDAO.findExpirantDans(30)
        req.setAttribute("derniersPaiements", paiementDAO.findAll()); // Limiter aux 5 derniers idéalement

        req.getRequestDispatcher("/views/dashboard.jsp").forward(req, resp);
    }
}
