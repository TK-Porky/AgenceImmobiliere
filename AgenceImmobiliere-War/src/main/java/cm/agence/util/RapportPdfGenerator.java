package cm.agence.util;

import cm.agence.entity.*;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RapportPdfGenerator {

    // Couleurs charte
    private static final DeviceRgb COLOR_PRIMARY   = new DeviceRgb(15,  110, 86);
    private static final DeviceRgb COLOR_LIGHT      = new DeviceRgb(225, 245, 238);
    private static final DeviceRgb COLOR_ACCENT     = new DeviceRgb(239, 159, 39);
    private static final DeviceRgb COLOR_GRAY_LIGHT = new DeviceRgb(241, 239, 232);
    private static final DeviceRgb COLOR_GRAY_TEXT  = new DeviceRgb(95,  94,  90);
    private static final DeviceRgb COLOR_DANGER     = new DeviceRgb(226, 75,  74);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =========================================================
    // QUITTANCE DE LOYER
    // =========================================================
    public static byte[] genererQuittance(PaiementLoyer p) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = openDoc(baos, PageSize.A4);

        ContratBail contrat  = p.getContrat();
        Locataire   loc      = contrat.getLocataire();
        BienImmobilier bien  = contrat.getBien();

        // En-tête
        addHeader(doc, "QUITTANCE DE LOYER", "N° " + p.getNumeroQuittance());

        // Infos principales
        doc.add(sectionTitle("Informations du paiement"));
        Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(infoTable, "Locataire",    loc.getNom() + " " + loc.getPrenom());
        addRow(infoTable, "Téléphone",    loc.getTelephone());
        addRow(infoTable, "Bien loué",    bien.getReference() + " — " + bien.getAdresse());
        addRow(infoTable, "Mois concerné", p.getMoisConcerne());
        addRow(infoTable, "Date paiement", p.getDatePaiement().format(FMT));
        addRow(infoTable, "Mode",
               p.getMode() != null ? p.getMode().name().replace("_", " ") : "—");
        doc.add(infoTable);
        doc.add(new Paragraph("\n"));

        // Montants
        doc.add(sectionTitle("Détail financier"));
        Table montantTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(montantTable, "Loyer contractuel",
               formatFcfa(contrat.getLoyerMensuelFcfa()));
        addRow(montantTable, "Montant payé",
               formatFcfa(p.getMontantPaye()));

        if (p.getPenaliteRetard() != null
                && p.getPenaliteRetard().compareTo(BigDecimal.ZERO) > 0) {
            Cell labelCell = new Cell().add(new Paragraph("Pénalité de retard"))
                    .setBackgroundColor(COLOR_GRAY_LIGHT).setPadding(6);
            Cell valCell = new Cell()
                    .add(new Paragraph(formatFcfa(p.getPenaliteRetard()))
                            .setFontColor(COLOR_DANGER).setBold())
                    .setPadding(6);
            montantTable.addCell(labelCell).addCell(valCell);
        }

        // Total en gras
        BigDecimal total = p.getMontantPaye().add(
                p.getPenaliteRetard() != null ? p.getPenaliteRetard() : BigDecimal.ZERO);
        Cell totalLabel = new Cell().add(new Paragraph("TOTAL RÉGLÉ").setBold())
                .setBackgroundColor(COLOR_PRIMARY)
                .setFontColor(ColorConstants.WHITE).setPadding(8);
        Cell totalVal = new Cell()
                .add(new Paragraph(formatFcfa(total)).setBold())
                .setBackgroundColor(COLOR_LIGHT).setPadding(8);
        montantTable.addCell(totalLabel).addCell(totalVal);
        doc.add(montantTable);

        doc.add(new Paragraph("\n\n"));

        // Signature
        Table sig = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100));
        sig.addCell(new Cell().add(
                new Paragraph("Signature du locataire :\n\n\n_____________________")
                        .setFontColor(COLOR_GRAY_TEXT)).setBorder(null));
        sig.addCell(new Cell().add(
                new Paragraph("Signature de l'agence :\n\n\n_____________________")
                        .setFontColor(COLOR_GRAY_TEXT)
                        .setTextAlignment(TextAlignment.RIGHT)).setBorder(null));
        doc.add(sig);

        addFooter(doc);
        doc.close();
        return baos.toByteArray();
    }

    // =========================================================
    // CONTRAT DE BAIL
    // =========================================================
    public static byte[] genererContratBail(ContratBail c) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = openDoc(baos, PageSize.A4);

        Locataire      loc  = c.getLocataire();
        BienImmobilier bien = c.getBien();
        Proprietaire   prop = bien.getProprietaire();

        addHeader(doc, "CONTRAT DE BAIL", "Contrat N° " + c.getId());

        // Parties
        doc.add(sectionTitle("1. Les parties"));

        doc.add(boldLabel("Bailleur (Propriétaire)"));
        Table bailleur = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(bailleur, "Nom complet", prop.getNom() + " " + prop.getPrenom());
        addRow(bailleur, "Téléphone",   prop.getTelephone());
        addRow(bailleur, "Email",       safe(prop.getEmail()));
        addRow(bailleur, "N° Pièce",    prop.getNumPiece());
        addRow(bailleur, "Adresse",     safe(prop.getAdresse()));
        doc.add(bailleur);
        doc.add(new Paragraph("\n"));

        doc.add(boldLabel("Preneur (Locataire)"));
        Table locTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(locTable, "Nom complet", loc.getNom() + " " + loc.getPrenom());
        addRow(locTable, "Téléphone",   loc.getTelephone());
        addRow(locTable, "Email",       safe(loc.getEmail()));
        addRow(locTable, "N° Pièce",    loc.getNumPiece());
        addRow(locTable, "Profession",  safe(loc.getProfession()));
        doc.add(locTable);

        // Bien
        doc.add(new Paragraph("\n"));
        doc.add(sectionTitle("2. Le bien loué"));
        Table bienTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(bienTable, "Référence",   bien.getReference());
        addRow(bienTable, "Type",        bien.getTypeBien().name());
        addRow(bienTable, "Adresse",     bien.getAdresse());
        addRow(bienTable, "Quartier",    safe(bien.getQuartier()));
        addRow(bienTable, "Superficie",
               bien.getSuperficieM2() != null ? bien.getSuperficieM2() + " m²" : "—");
        addRow(bienTable, "Description", safe(bien.getDescription()));
        doc.add(bienTable);

        // Conditions financières
        doc.add(new Paragraph("\n"));
        doc.add(sectionTitle("3. Conditions financières"));
        Table finTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(finTable, "Loyer mensuel",    formatFcfa(c.getLoyerMensuelFcfa()));
        addRow(finTable, "Caution versée",
               loc.getCautionVersee() != null
                       ? formatFcfa(loc.getCautionVersee()) : "0 FCFA");
        addRow(finTable, "Jour d'échéance",  "Le " + c.getJourEcheance() + " de chaque mois");
        addRow(finTable, "Mode(s) accepté(s)", "Espèces / Virement / Mobile Money");
        doc.add(finTable);

        // Durée
        doc.add(new Paragraph("\n"));
        doc.add(sectionTitle("4. Durée du contrat"));
        Table dureeTable = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addRow(dureeTable, "Date de début", c.getDateDebut().format(FMT));
        addRow(dureeTable, "Date de fin",
               c.getDateFin() != null ? c.getDateFin().format(FMT) : "Indéterminée");
        addRow(dureeTable, "Statut", c.getStatut().name());
        doc.add(dureeTable);

        // Clauses
        doc.add(new Paragraph("\n"));
        doc.add(sectionTitle("5. Clauses particulières"));
        doc.add(new Paragraph(
            "Le locataire s'engage à payer le loyer à la date d'échéance convenue. "
          + "Tout retard de paiement entraîne une pénalité calculée par l'agence. "
          + "Le locataire doit maintenir le bien en bon état et informer le propriétaire "
          + "de toute dégradation dans les 48 heures. "
          + "La résiliation du contrat doit être notifiée avec un préavis d'un mois minimum."
        ).setFontColor(COLOR_GRAY_TEXT).setFontSize(10));

        // Signatures
        doc.add(new Paragraph("\n\n"));
        doc.add(sectionTitle("6. Signatures"));
        doc.add(new Paragraph(
            "Fait à Yaoundé, le " + LocalDate.now().format(FMT)
        ).setFontColor(COLOR_GRAY_TEXT));
        doc.add(new Paragraph("\n\n"));

        Table sig = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100));
        sig.addCell(new Cell().add(
                new Paragraph("Le Bailleur :\n\n\n\n_____________________\n"
                        + prop.getNom() + " " + prop.getPrenom())
                        .setFontColor(COLOR_GRAY_TEXT)).setBorder(null));
        sig.addCell(new Cell().add(
                new Paragraph("Le Preneur :\n\n\n\n_____________________\n"
                        + loc.getNom() + " " + loc.getPrenom())
                        .setFontColor(COLOR_GRAY_TEXT)
                        .setTextAlignment(TextAlignment.RIGHT)).setBorder(null));
        doc.add(sig);

        addFooter(doc);
        doc.close();
        return baos.toByteArray();
    }

    // =========================================================
    // RAPPORT D'OCCUPATION
    // =========================================================
    public static byte[] genererRapportOccupation(
            List<BienImmobilier> biens,
            long total, long loues, long disponibles,
            long aVendre, long enTravaux) throws Exception {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = openDoc(baos, PageSize.A4.rotate()); // paysage

        addHeader(doc, "RAPPORT D'OCCUPATION DU PARC",
                  "Généré le " + LocalDate.now().format(FMT));

        // Résumé
        doc.add(sectionTitle("Résumé statistique"));
        Table resume = new Table(UnitValue.createPercentArray(new float[]{1,1,1,1,1}))
                .setWidth(UnitValue.createPercentValue(100));

        long taux = total > 0 ? (loues * 100 / total) : 0;
        addStatCell(resume, "Total biens",     String.valueOf(total));
        addStatCell(resume, "Loués",           String.valueOf(loues));
        addStatCell(resume, "Disponibles",     String.valueOf(disponibles));
        addStatCell(resume, "À vendre",        String.valueOf(aVendre));
        addStatCell(resume, "Taux occupation", taux + "%");
        doc.add(resume);
        doc.add(new Paragraph("\n"));

        // Tableau détaillé
        doc.add(sectionTitle("Détail des biens"));
        Table table = new Table(UnitValue.createPercentArray(
                new float[]{1.2f, 1.2f, 2.5f, 1f, 1.5f, 1.5f, 1.1f}))
                .setWidth(UnitValue.createPercentValue(100));

        // En-têtes
        String[] headers = {"Référence","Type","Adresse","Superficie",
                            "Loyer (FCFA)","Propriétaire","Statut"};
        for (String h : headers) {
            table.addHeaderCell(new Cell()
                    .add(new Paragraph(h).setBold().setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(COLOR_PRIMARY).setPadding(6));
        }

        // Lignes
        boolean alt = false;
        for (BienImmobilier b : biens) {
            DeviceRgb rowBg = alt ? COLOR_GRAY_LIGHT : new DeviceRgb(255,255,255);
            alt = !alt;

            addTableCell(table, b.getReference(),      rowBg);
            addTableCell(table, b.getTypeBien() != null ? b.getTypeBien().name() : "—", rowBg);
            addTableCell(table,
                b.getAdresse() + (b.getQuartier() != null && !b.getQuartier().isBlank()
                        ? " (" + b.getQuartier() + ")" : ""), rowBg);
            addTableCell(table,
                b.getSuperficieM2() != null ? b.getSuperficieM2() + " m²" : "—", rowBg);
            addTableCell(table, formatFcfa(b.getLoyerMensuelFcfa()), rowBg);
            
            String propName = "—";
            if (b.getProprietaire() != null) {
                propName = b.getProprietaire().getNom() + " " + b.getProprietaire().getPrenom();
            }
            addTableCell(table, propName, rowBg);

            // Statut coloré
            String statutLabel = b.getStatut().name();
            DeviceRgb statutColor = switch (b.getStatut()) {
                case LOUE       -> COLOR_PRIMARY;
                case DISPONIBLE -> new DeviceRgb(59, 109, 17);
                case A_VENDRE   -> COLOR_ACCENT;
                default         -> COLOR_GRAY_TEXT;
            };
            table.addCell(new Cell()
                    .add(new Paragraph(statutLabel)
                            .setFontColor(statutColor).setBold().setFontSize(9))
                    .setBackgroundColor(rowBg).setPadding(5));
        }
        doc.add(table);

        addFooter(doc);
        doc.close();
        return baos.toByteArray();
    }

    // =========================================================
    // RAPPORT LOYERS MENSUELS
    // =========================================================
    public static byte[] genererRapportLoyers(
            List<Object[]> rows,
            double totalCollecte, double totalAttendu) throws Exception {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = openDoc(baos, PageSize.A4);

        addHeader(doc, "RAPPORT DES LOYERS MENSUELS",
                  "Généré le " + LocalDate.now().format(FMT));

        // Résumé
        doc.add(sectionTitle("Résumé de la période"));
        Table resume = new Table(UnitValue.createPercentArray(new float[]{1,1,1}))
                .setWidth(UnitValue.createPercentValue(100));
        double taux = totalAttendu > 0 ? (totalCollecte * 100.0 / totalAttendu) : 0;
        addStatCell(resume, "Total collecté",  String.format("%.0f FCFA", totalCollecte));
        addStatCell(resume, "Total attendu",   String.format("%.0f FCFA", totalAttendu));
        addStatCell(resume, "Taux de collecte", String.format("%.1f%%", taux));
        doc.add(resume);
        doc.add(new Paragraph("\n"));

        // Tableau
        doc.add(sectionTitle("Détail par mois"));
        Table table = new Table(UnitValue.createPercentArray(
                new float[]{1.2f, 1f, 1.5f, 1.5f, 1.5f, 1f}))
                .setWidth(UnitValue.createPercentValue(100));

        String[] headers = {"Mois","Paiements","Collecté (FCFA)",
                            "Attendu (FCFA)","Écart (FCFA)","Taux"};
        for (String h : headers) {
            table.addHeaderCell(new Cell()
                    .add(new Paragraph(h).setBold().setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(COLOR_PRIMARY).setPadding(6));
        }

        boolean alt = false;
        for (Object[] row : rows) {
            DeviceRgb rowBg = alt ? COLOR_GRAY_LIGHT : new DeviceRgb(255,255,255);
            alt = !alt;

            String mois     = row[0] != null ? row[0].toString() : "";
            long   nb       = row[1] != null ? ((Number)row[1]).longValue()   : 0L;
            double collecte = row[2] != null ? ((Number)row[2]).doubleValue() : 0.0;
            double attendu  = row[3] != null ? ((Number)row[3]).doubleValue() : 0.0;
            double ecart    = collecte - attendu;
            double tauxRow  = attendu > 0 ? (collecte * 100.0 / attendu) : 0.0;

            addTableCell(table, mois,                              rowBg);
            addTableCell(table, String.valueOf(nb),                rowBg);
            addTableCell(table, String.format("%.0f", collecte),   rowBg);
            addTableCell(table, String.format("%.0f", attendu),    rowBg);

            // Écart coloré
            DeviceRgb ecartColor = ecart >= 0 ? new DeviceRgb(59,109,17) : COLOR_DANGER;
            table.addCell(new Cell()
                    .add(new Paragraph(String.format("%+.0f", ecart))
                            .setFontColor(ecartColor).setBold())
                    .setBackgroundColor(rowBg).setPadding(5));

            DeviceRgb tauxColor = tauxRow >= 100 ? new DeviceRgb(59,109,17)
                                : tauxRow >= 70  ? COLOR_ACCENT
                                :                  COLOR_DANGER;
            table.addCell(new Cell()
                    .add(new Paragraph(String.format("%.1f%%", tauxRow))
                            .setFontColor(tauxColor).setBold())
                    .setBackgroundColor(rowBg).setPadding(5));
        }
        doc.add(table);

        addFooter(doc);
        doc.close();
        return baos.toByteArray();
    }

    // =========================================================
    // HELPERS PRIVÉS
    // =========================================================
    private static Document openDoc(ByteArrayOutputStream baos, PageSize size)
            throws Exception {
        PdfWriter   writer = new PdfWriter(baos);
        PdfDocument pdf    = new PdfDocument(writer);
        pdf.setDefaultPageSize(size);
        Document doc = new Document(pdf);
        doc.setMargins(36, 36, 36, 36);
        return doc;
    }

    private static void addHeader(Document doc, String title, String subtitle)
            throws Exception {
        Table header = new Table(UnitValue.createPercentArray(new float[]{3, 1}))
                .setWidth(UnitValue.createPercentValue(100));

        Cell left = new Cell().add(
                new Paragraph("🏘 AGENCE IMMOBILIÈRE")
                        .setBold().setFontSize(18).setFontColor(COLOR_PRIMARY))
                .add(new Paragraph(title)
                        .setBold().setFontSize(13).setFontColor(COLOR_GRAY_TEXT))
                .add(new Paragraph(subtitle).setFontSize(10).setFontColor(COLOR_GRAY_TEXT))
                .setBorder(null);

        Cell right = new Cell().add(
                new Paragraph(LocalDate.now().format(FMT))
                        .setTextAlignment(TextAlignment.RIGHT)
                        .setFontColor(COLOR_GRAY_TEXT).setFontSize(10))
                .setBorder(null);

        header.addCell(left).addCell(right);
        doc.add(header);

        // Ligne séparatrice
        doc.add(new Paragraph(" ")
                .setBorderBottom(new com.itextpdf.layout.borders.SolidBorder(COLOR_PRIMARY, 2))
                .setMarginBottom(10));
    }

    private static Paragraph sectionTitle(String text) {
        return new Paragraph(text)
                .setBold().setFontSize(11)
                .setFontColor(COLOR_PRIMARY)
                .setMarginTop(8).setMarginBottom(4);
    }

    private static Paragraph boldLabel(String text) {
        return new Paragraph(text)
                .setBold().setFontSize(10)
                .setFontColor(COLOR_GRAY_TEXT)
                .setMarginBottom(2);
    }

    private static void addRow(Table t, String label, String value) {
        t.addCell(new Cell()
                .add(new Paragraph(label).setBold().setFontSize(9)
                        .setFontColor(COLOR_GRAY_TEXT))
                .setBackgroundColor(COLOR_GRAY_LIGHT).setPadding(5));
        t.addCell(new Cell()
                .add(new Paragraph(value != null ? value : "—").setFontSize(9))
                .setPadding(5));
    }

    private static void addStatCell(Table t, String label, String value) {
        t.addCell(new Cell()
                .add(new Paragraph(label)
                        .setFontSize(9).setFontColor(COLOR_GRAY_TEXT)
                        .setTextAlignment(TextAlignment.CENTER))
                .add(new Paragraph(value)
                        .setBold().setFontSize(14).setFontColor(COLOR_PRIMARY)
                        .setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(COLOR_LIGHT)
                .setPadding(8).setTextAlignment(TextAlignment.CENTER));
    }

    private static void addTableCell(Table t, String value, DeviceRgb bg) {
        t.addCell(new Cell()
                .add(new Paragraph(value != null ? value : "—").setFontSize(9))
                .setBackgroundColor(bg).setPadding(5));
    }

    private static void addFooter(Document doc) {
        doc.add(new Paragraph("\n"));
        doc.add(new Paragraph(
            "Document généré automatiquement par le système de gestion Agence Immobilière — "
          + "ICT 423 Jakarta EE / WildFly — " + LocalDate.now().getYear())
                .setFontSize(8).setFontColor(COLOR_GRAY_TEXT)
                .setTextAlignment(TextAlignment.CENTER)
                .setBorderTop(new com.itextpdf.layout.borders.SolidBorder(COLOR_GRAY_TEXT, 0.5f))
                .setPaddingTop(6));
    }

    private static String formatFcfa(BigDecimal val) {
        if (val == null) return "0 FCFA";
        return String.format("%,.0f FCFA", val.doubleValue())
                     .replace(",", " ");
    }

    private static String safe(String val) {
        return val != null && !val.isBlank() ? val : "—";
    }
}