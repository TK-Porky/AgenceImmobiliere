package cm.agence.util;

import cm.agence.entity.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvExporter {

    // ===== PROPRIÉTAIRES =====
    public static void exportProprietaires(
            List<Proprietaire> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "proprietaires.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("ID;Nom;Prénom;Téléphone;Email;N° Pièce;Adresse;Nb Biens");
        for (Proprietaire p : list) {
            pw.printf("%d;%s;%s;%s;%s;%s;%s;%d%n",
                p.getId(),
                safe(p.getNom()),
                safe(p.getPrenom()),
                safe(p.getTelephone()),
                safe(p.getEmail()),
                safe(p.getNumPiece()),
                safe(p.getAdresse()),
                p.getBiens() == null ? 0 : p.getBiens().size()
            );
        }
        pw.flush();
    }

    // ===== LOCATAIRES =====
    public static void exportLocataires(
            List<Locataire> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "locataires.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("ID;Nom;Prénom;Téléphone;Email;N° Pièce;Profession;Caution (FCFA)");
        for (Locataire l : list) {
            pw.printf("%d;%s;%s;%s;%s;%s;%s;%s%n",
                l.getId(),
                safe(l.getNom()),
                safe(l.getPrenom()),
                safe(l.getTelephone()),
                safe(l.getEmail()),
                safe(l.getNumPiece()),
                safe(l.getProfession()),
                l.getCautionVersee()
            );
        }
        pw.flush();
    }

    // ===== BIENS IMMOBILIERS =====
    public static void exportBiens(
            List<BienImmobilier> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "biens_immobiliers.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("ID;Référence;Type;Adresse;Quartier;Superficie (m²);" +
                   "Loyer (FCFA);Propriétaire;Statut");
        for (BienImmobilier b : list) {
            pw.printf("%d;%s;%s;%s;%s;%s;%s;%s;%s%n",
                b.getId(),
                safe(b.getReference()),
                safe(b.getTypeBien() != null ? b.getTypeBien().name() : ""),
                safe(b.getAdresse()),
                safe(b.getQuartier()),
                b.getSuperficieM2(),
                b.getLoyerMensuelFcfa(),
                safe(b.getProprietaire().getNom() + " " + b.getProprietaire().getPrenom()),
                safe(b.getStatut() != null ? b.getStatut().name() : "")
            );
        }
        pw.flush();
    }

    // ===== CONTRATS =====
    public static void exportContrats(
            List<ContratBail> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "contrats_bail.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("ID;Bien;Locataire;Date début;Date fin;" +
                   "Loyer (FCFA);Jour échéance;Statut");
        for (ContratBail c : list) {
            pw.printf("%d;%s;%s;%s;%s;%s;%d;%s%n",
                c.getId(),
                safe(c.getBien().getReference() + " - " + c.getBien().getAdresse()),
                safe(c.getLocataire().getNom() + " " + c.getLocataire().getPrenom()),
                c.getDateDebut(),
                c.getDateFin() != null ? c.getDateFin() : "Indéterminée",
                c.getLoyerMensuelFcfa(),
                c.getJourEcheance(),
                safe(c.getStatut() != null ? c.getStatut().name() : "")
            );
        }
        pw.flush();
    }

    // ===== PAIEMENTS =====
    public static void exportPaiements(
            List<PaiementLoyer> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "paiements_loyer.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("ID;N° Quittance;Locataire;Bien;Mois;" +
                   "Montant (FCFA);Mode;Date paiement;Pénalité (FCFA)");
        for (PaiementLoyer p : list) {
            pw.printf("%d;%s;%s;%s;%s;%s;%s;%s;%s%n",
                p.getId(),
                safe(p.getNumeroQuittance()),
                safe(p.getContrat().getLocataire().getNom()
                     + " " + p.getContrat().getLocataire().getPrenom()),
                safe(p.getContrat().getBien().getReference()),
                safe(p.getMoisConcerne()),
                p.getMontantPaye(),
                safe(p.getMode() != null ? p.getMode().name() : ""),
                p.getDatePaiement(),
                p.getPenaliteRetard()
            );
        }
        pw.flush();
    }

    // ===== RAPPORT OCCUPATION =====
    public static void exportOccupation(
            List<BienImmobilier> list, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "rapport_occupation.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("Référence;Type;Adresse;Quartier;" +
                   "Loyer (FCFA);Propriétaire;Locataire actuel;Statut");
        for (BienImmobilier b : list) {
            // Cherche locataire du contrat ACTIF
            String locataire = "—";
            if (b.getContrats() != null) {
                locataire = b.getContrats().stream()
                    .filter(c -> c.getStatut() != null &&
                                 c.getStatut().name().equals("ACTIF"))
                    .findFirst()
                    .map(c -> c.getLocataire().getNom()
                               + " " + c.getLocataire().getPrenom())
                    .orElse("—");
            }
            pw.printf("%s;%s;%s;%s;%s;%s;%s;%s%n",
                safe(b.getReference()),
                safe(b.getTypeBien() != null ? b.getTypeBien().name() : ""),
                safe(b.getAdresse()),
                safe(b.getQuartier()),
                b.getLoyerMensuelFcfa(),
                safe(b.getProprietaire().getNom() + " " + b.getProprietaire().getPrenom()),
                safe(locataire),
                safe(b.getStatut() != null ? b.getStatut().name() : "")
            );
        }
        pw.flush();
    }

    // ===== LOYERS MENSUELS =====
    public static void exportLoyersMensuel(
            List<Object[]> rows, HttpServletResponse resp) throws IOException {

        setCsvHeaders(resp, "loyers_mensuels.csv");
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        pw.println("Mois;Nb paiements;Total collecté (FCFA);Total attendu (FCFA);" +
                   "Écart (FCFA);Taux (%)");
        for (Object[] row : rows) {
            // row : [moisConcerne, nbPaiements, totalCollecte, totalAttendu]
            String  mois      = safe(row[0] != null ? row[0].toString() : "");
            long    nb        = row[1] != null ? ((Number) row[1]).longValue()   : 0L;
            double  collecte  = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            double  attendu   = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
            double  ecart     = collecte - attendu;
            double  taux      = attendu > 0 ? (collecte * 100.0 / attendu) : 0.0;
            pw.printf("%s;%d;%.2f;%.2f;%.2f;%.1f%n",
                mois, nb, collecte, attendu, ecart, taux);
        }
        pw.flush();
    }

    // ===== HELPERS =====
    private static void setCsvHeaders(HttpServletResponse resp, String filename)
            throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition",
                       "attachment; filename=\"" + filename + "\"");
        // BOM UTF-8 pour Excel
        resp.getOutputStream().write(new byte[]{(byte)0xEF, (byte)0xBB, (byte)0xBF});
    }

    /** Échappe le point-virgule et les guillemets pour CSV */
    private static String safe(String val) {
        if (val == null) return "";
        val = val.replace("\"", "\"\"");
        if (val.contains(";") || val.contains("\n") || val.contains("\"")) {
            val = "\"" + val + "\"";
        }
        return val;
    }
}