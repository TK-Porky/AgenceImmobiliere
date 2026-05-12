package cm.agence.servlet;

import cm.agence.dao.ProprietaireDAO;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @EJB
    private ProprietaireDAO proprietaireDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Support pour 'login' ou 'email' selon le formulaire
        String login = req.getParameter("login");
        if (login == null) login = req.getParameter("email");
        
        String password = req.getParameter("password");

        // Authentification simplifiée
        if (("admin@agence.cm".equals(login) || "admin".equals(login)) && "admin".equals(password)) {
            HttpSession session = req.getSession();
            session.setAttribute("user", "Administrateur");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            req.setAttribute("error", "Identifiants invalides");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
