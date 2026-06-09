package cm.agence.service;

import cm.agence.dao.ContratBailDAO;
import cm.agence.entity.ContratBail;
import cm.agence.util.ConfigUtil;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service d'envoi de SMS via l'API REST Africa's Talking.
 *
 * <h2>Sandbox (tests gratuits)</h2>
 * <ol>
 *   <li>Créer un compte sur <a href="https://account.africastalking.com/auth/register">
 *       account.africastalking.com</a></li>
 *   <li>Aller dans « Sandbox » → API Key</li>
 *   <li>Configurer les propriétés JVM du serveur d'application :
 *   <pre>
 *     -Dsms.at.username=sandbox
 *     -Dsms.at.apikey=VOTRE_CLE_SANDBOX
 *   </pre></li>
 * </ol>
 *
 * <h2>Production</h2>
 * <pre>
 *   -Dsms.at.username=MON_APP
 *   -Dsms.at.apikey=CLE_PRODUCTION
 *   -Dsms.at.sender=AGENCE          (optionnel — identifiant expéditeur)
 * </pre>
 *
 * <h2>Messages envoyés</h2>
 * <ul>
 *   <li>Relance loyer :
 *       {@code Loyer de [mois] pour [bien] non recu. Echeance depassee depuis [N] jours}</li>
 *   <li>Expiration bail :
 *       {@code Le bail de [locataire] pour le [bien] expire dans [N] Jours.}</li>
 * </ul>
 */
public class SmsService {

    private static volatile SmsService instance;

    public static SmsService getInstance() {
        if (instance == null) {
            synchronized (SmsService.class) {
                if (instance == null) instance = new SmsService();
            }
        }
        return instance;
    }

    private SmsService() { init(); }

    private static final Logger LOG = Logger.getLogger(SmsService.class.getName());

    // ── URLs Africa's Talking ──────────────────────────────────────────────
    private static final String AT_API_SEND =
        "https://api.africastalking.com/version1/messaging";
    private static final String AT_SANDBOX_SEND =
        "https://api.sandbox.africastalking.com/version1/messaging";

    // ── Configuration via ConfigUtil (Système, Env ou Fichier) ───────────
    private static final String USERNAME  = ConfigUtil.getProperty("sms.at.username", "sandbox");
    private static final String API_KEY   = ConfigUtil.getProperty("sms.at.apikey",   "");
    private static final String SENDER_ID = ConfigUtil.getProperty("sms.at.sender",   "");

    /** URL réelle (sandbox si username == "sandbox", prod sinon). */
    private static final String API_URL =
        "sandbox".equalsIgnoreCase(USERNAME) ? AT_SANDBOX_SEND : AT_API_SEND;

    /** true si une clé API a été fournie au démarrage. */
    private boolean actif = false;

    private HttpClient httpClient;
    private final ContratBailDAO contratDAO = new ContratBailDAO();

    // ── Lifecycle ──────────────────────────────────────────────────────────

        private void init() {
        httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

        if (API_KEY == null || API_KEY.isBlank()) {
            LOG.warning("[SmsService] Clé API Africa's Talking non configurée " +
                        "(sms.at.apikey). Les SMS ne seront pas envoyés.");
        } else {
            actif = true;
            LOG.info("[SmsService] Africa's Talking initialisé — " +
                     "username=" + USERNAME + " | url=" + API_URL);
        }
    }

    // ── API publique ───────────────────────────────────────────────────────

    /**
     * Envoie une relance loyer au locataire.
     *
     * <p>Message : {@code Loyer de [moisConcerne] pour [ref - adresse] non recu.
     * Echeance depassee depuis [joursRetard] jours}
     */
    public boolean envoyerRelanceLoyer(ContratBail contrat,
                                        String moisConcerne,
                                        int joursRetard) {
        String bien = contrat.getBien().getReference()
                    + " - " + contrat.getBien().getAdresse();
        String message = String.format(
            "Loyer de %s pour %s non recu. Echeance depassee depuis %d jours",
            moisConcerne, bien, joursRetard
        );
        return envoyerSms(contrat.getLocataire().getTelephone(), message);
    }

    /**
     * Envoie une alerte d'expiration de bail au locataire.
     *
     * <p>Message : {@code Le bail de [prenom nom] pour le [ref - adresse] expire dans [N] Jours.}
     */
    public boolean envoyerAlerteExpirationBail(ContratBail contrat) {
        String locataire = contrat.getLocataire().getPrenom()
                         + " " + contrat.getLocataire().getNom();
        String bien = contrat.getBien().getReference()
                    + " - " + contrat.getBien().getAdresse();
        long joursRestants = ChronoUnit.DAYS.between(
            LocalDate.now(), contrat.getDateFin()
        );
        String message = String.format(
            "Le bail de %s pour le %s expire dans %d Jours.",
            locataire, bien, joursRestants
        );
        return envoyerSms(contrat.getLocataire().getTelephone(), message);
    }

    /**
     * Envoie les relances aux locataires dont le loyer du mois courant
     * n'est pas payé et dont l'échéance est dépassée.
     *
     * @return nombre de SMS envoyés avec succès
     */
    public int envoyerRelancesLoyersImpayes() {
        String moisCourant = LocalDate.now().toString().substring(0, 7);
        List<ContratBail> impayes = contratDAO.findAvecLoyerImpaye(moisCourant);
        int envoyes = 0;
        for (ContratBail c : impayes) {
            int joursRetard = LocalDate.now().getDayOfMonth() - c.getJourEcheance();
            if (joursRetard > 0 && envoyerRelanceLoyer(c, moisCourant, joursRetard)) {
                envoyes++;
            }
        }
        LOG.info("[SmsService] Relances loyers : " + envoyes
                 + "/" + impayes.size() + " envoyés.");
        return envoyes;
    }

    /**
     * Envoie les alertes pour les baux expirant dans les 30 jours.
     *
     * @return nombre de SMS envoyés avec succès
     */
    public int envoyerAlertesExpirationBaux() {
        List<ContratBail> expirants = contratDAO.findExpirantDans(30);
        int envoyes = 0;
        for (ContratBail c : expirants) {
            if (envoyerAlerteExpirationBail(c)) {
                envoyes++;
            }
        }
        LOG.info("[SmsService] Alertes bail : " + envoyes
                 + "/" + expirants.size() + " envoyés.");
        return envoyes;
    }

    /** Envoie un SMS libre à un numéro donné. */
    public boolean envoyerSmsLibre(String telephone, String message) {
        return envoyerSms(telephone, message);
    }

    /** {@code true} si la clé API est configurée. */
    public boolean isActif() {
        return actif;
    }

    // ── Envoi HTTP ─────────────────────────────────────────────────────────

    private boolean envoyerSms(String telephone, String message) {
        if (!actif) {
            LOG.warning("[SmsService] SMS non envoyé (clé API absente) → "
                        + telephone + " : " + message);
            return false;
        }
        try {
            String body = "username=" + encode(USERNAME)
                        + "&to="      + encode(telephone)
                        + "&message=" + encode(message)
                        + (SENDER_ID.isBlank() ? "" : "&from=" + encode(SENDER_ID));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("apiKey",       API_KEY)
                .header("Accept",       "application/json")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            String responseBody = response.body();
            boolean ok = response.statusCode() == 200 || response.statusCode() == 201;
            
            if (ok) {
                LOG.info("[SmsService] Réponse API (Succès) : " + responseBody);
                // Africa's Talking peut renvoyer un succès HTTP mais un échec dans le JSON
                if (responseBody.contains("\"status\": \"Success\"") || responseBody.contains("\"SMSMessageData\"")) {
                    LOG.info("[SmsService] SMS envoyé avec succès à " + telephone);
                } else {
                    LOG.warning("[SmsService] SMS potentiellement non envoyé. Vérifiez la réponse : " + responseBody);
                }
            } else {
                LOG.warning("[SmsService] Échec HTTP " + response.statusCode()
                            + " → " + telephone + " | Corps : " + responseBody);
            }
            return ok;

        } catch (IOException | InterruptedException e) {
            LOG.log(Level.SEVERE, "[SmsService] Erreur réseau → " + telephone, e);
            return false;
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
