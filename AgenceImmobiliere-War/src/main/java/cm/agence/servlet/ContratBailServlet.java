package cm.agence.servlet;

import cm.agence.dao.BienImmobilierDAO;
import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.entity.ContratBail;
import cm.agence.enums.StatutContrat;
import cm.agence.util.CsvExporter;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet("/servlet/contrats")
public class ContratBailServlet extends HttpServlet {

    @EJB private ContratBailDAO contratDAO;
    @EJB private LocataireDAO locataireDAO;
    @EJB private BienImmobilierDAO bienDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("csv".equals(req.getParameter("export"))) {
            CsvExporter.exportContrats(contratDAO.findAll(), resp);
            return;
        }
        
        if ("new".equals(action)) {
            req.setAttribute("locataires", locataireDAO.findAll());
            req.setAttribute("biens", bienDAO.findAll()); // Idéalement seulement les DISPONIBLES
            req.getRequestDispatcher("/views/contrats/form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("contrats", contratDAO.findAll());
        req.getRequestDispatcher("/views/contrats/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        ContratBail c = new ContratBail();
        
        c.setDateDebut(LocalDate.parse(req.getParameter("dateDebut")));
        String dateFin = req.getParameter("dateFin");
        if (dateFin != null && !dateFin.isEmpty()) {
            c.setDateFin(LocalDate.parse(dateFin));
        }
        
        c.setLoyerMensuelFcfa(new BigDecimal(req.getParameter("loyerMensuel")));
        c.setStatut(StatutContrat.ACTIF);
        
        String locIdStr = req.getParameter("locataireId");
        String bienIdStr = req.getParameter("bienId");
        
        if (locIdStr == null || locIdStr.isEmpty() || bienIdStr == null || bienIdStr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/servlet/contrats?error=missing_data");
            return;
        }

        c.setLocataire(locataireDAO.findById(Long.parseLong(locIdStr)));
        c.setBien(bienDAO.findById(Long.parseLong(bienIdStr)));

        contratDAO.save(c);

        resp.sendRedirect(req.getContextPath() + "/servlet/contrats?success=1");
    }
}
