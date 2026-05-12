package cm.agence.util;

import cm.agence.entity.PaiementLoyer;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import java.io.ByteArrayOutputStream;

public class QuittanceGenerator {

    public static byte[] genererQuittance(PaiementLoyer p) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        // En-tête
        doc.add(new Paragraph("AGENCE IMMOBILIÈRE")
            .setTextAlignment(TextAlignment.CENTER).setBold().setFontSize(16));
        doc.add(new Paragraph("QUITTANCE DE LOYER")
            .setTextAlignment(TextAlignment.CENTER).setFontSize(14));
        doc.add(new Paragraph("N° : " + p.getNumeroQuittance()));

        // Détails
        var contrat  = p.getContrat();
        var locataire = contrat.getLocataire();
        var bien     = contrat.getBien();

        doc.add(new Paragraph("Locataire : " +
            locataire.getNom() + " " + locataire.getPrenom()));
        doc.add(new Paragraph("Bien : " + bien.getReference() +
            " — " + bien.getAdresse()));
        doc.add(new Paragraph("Mois concerné : " + p.getMoisConcerne()));
        doc.add(new Paragraph("Montant payé : " +
            p.getMontantPaye() + " FCFA"));
        doc.add(new Paragraph("Mode : " + p.getMode()));
        doc.add(new Paragraph("Date : " + p.getDatePaiement()));

        if (p.getPenaliteRetard() != null &&
            p.getPenaliteRetard().compareTo(java.math.BigDecimal.ZERO) > 0) {
            doc.add(new Paragraph("Pénalité retard : " +
                p.getPenaliteRetard() + " FCFA").setFontColor(
                    com.itextpdf.kernel.colors.ColorConstants.RED));
        }

        doc.add(new Paragraph("\n\nSignature de l'agence : _____________________")
            .setTextAlignment(TextAlignment.RIGHT));

        doc.close();
        return baos.toByteArray();
    }
}