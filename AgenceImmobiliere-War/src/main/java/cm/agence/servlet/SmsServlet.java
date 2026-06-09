package cm.agence.servlet;

import cm.agence.dao.ContratBailDAO;
import cm.agence.dao.LocataireDAO;
import cm.agence.entity.ContratBail;
import cm.agence.service.SmsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Servlet de déclenchement manuel des SMS.
 *
 * <p>Actions disponibles via POST :
 * <ul>
 *   <li>{@code action=relances_loyers}  — envoie les relances loyers impayés du mois courant</li>
 *   <li>{@code action=alertes_baux}     — envoie les alertes pour les baux expirant dans 30 jours</li>
 *   <li>{@code action=sms_unitaire&contratId=X&type=loyer&mois=AAAA-MM&joursRetard=N} — relance individuelle</li>
 *   <li>{@code action=sms_unitaire&contratId=X&type=bail}                              — alerte individuelle</li>
 * </ul>
 */
public class SmsServlet extends HttpServlet {

    private SmsService smsService;
    private ContratBailDAO contratDAO;
    private LocataireDAO locataireDAO;

    @Override
    public void init() throws jakarta.servlet.ServletException {
        smsService   = SmsService.getInstance();
        contratDAO   = new ContratBailDAO();
        locataireDAO = new LocataireDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("modemActif", smsService.isActif());
        req.setAttribute("locataires", locataireDAO.findLocatairesActifs());
        req.getRequestDispatcher("/WEB-INF/views/sms/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String resultat;

        try {
            switch (action == null ? "" : action) {

                case "relances_loyers": {
                    int nb = smsService.envoyerRelancesLoyersImpayes();
                    resultat = nb + " relance(s) loyer envoyée(s) avec succès.";
                    break;
                }

                case "alertes_baux": {
                    int nb = smsService.envoyerAlertesExpirationBaux();
                    resultat = nb + " alerte(s) d'expiration de bail envoyée(s) avec succès.";
                    break;
                }

                case "sms_libre": {
                    String telephone = req.getParameter("telephone");
                    String message = req.getParameter("message");
                    if (telephone == null || message == null || telephone.isBlank() || message.isBlank()) {
                        resultat = "Erreur : numéro ou message manquant.";
                    } else {
                        boolean ok = smsService.envoyerSmsLibre(telephone, message);
                        resultat = ok ? "SMS envoyé avec succès à " + telephone : "Échec de l'envoi à " + telephone;
                    }
                    break;
                }

                case "sms_unitaire": {
                    Long contratId = parseLong(req.getParameter("contratId"));
                    String type = req.getParameter("type");

                    if (contratId == null) {
                        resultat = "Erreur : identifiant de contrat manquant.";
                        break;
                    }

                    ContratBail contrat = contratDAO.findByIdWithDetails(contratId);
                    if (contrat == null) {
                        resultat = "Erreur : contrat introuvable (id=" + contratId + ").";
                        break;
                    }

                    if ("loyer".equals(type)) {
                        String mois = req.getParameter("mois");
                        int joursRetard = parseInt(req.getParameter("joursRetard"), 1);
                        boolean ok = smsService.envoyerRelanceLoyer(contrat, mois, joursRetard);
                        resultat = ok ? "SMS de relance loyer envoyé." : "Échec d'envoi du SMS.";

                    } else if ("bail".equals(type)) {
                        boolean ok = smsService.envoyerAlerteExpirationBail(contrat);
                        resultat = ok ? "SMS d'alerte bail envoyé." : "Échec d'envoi du SMS.";

                    } else {
                        resultat = "Erreur : type de SMS inconnu (" + type + ").";
                    }
                    break;
                }

                default:
                    resultat = "Erreur : action inconnue.";
            }
        } catch (Exception e) {
            resultat = "Erreur inattendue : " + e.getMessage();
        }

        req.setAttribute("modemActif", smsService.isActif());
        req.setAttribute("smsResultat", resultat);
        req.setAttribute("locataires", locataireDAO.findLocatairesActifs());
        req.getRequestDispatcher("/WEB-INF/views/sms/index.jsp").forward(req, resp);
    }

    // ------------------------------------------------------------------ helpers

    private Long parseLong(String s) {
        try { return s != null ? Long.parseLong(s.trim()) : null; }
        catch (NumberFormatException e) { return null; }
    }

    private int parseInt(String s, int defaut) {
        try { return s != null ? Integer.parseInt(s.trim()) : defaut; }
        catch (NumberFormatException e) { return defaut; }
    }
}
