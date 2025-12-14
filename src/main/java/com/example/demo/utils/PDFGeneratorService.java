package com.example.demo.utils;

import com.example.demo.models.Facture;
import com.example.demo.models.LigneFacture;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PDFGeneratorService {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH);

    public byte[] genererFacturePDF(Facture facture) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, outputStream);

            document.open();

            // En-tête
            Paragraph titre = new Paragraph("FACTURE",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, Color.DARK_GRAY));
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(20);
            document.add(titre);

            // Informations société
            Paragraph societe = new Paragraph("E-COMMERCE PRO\n123 Rue du Commerce\n75001 Paris\nSIRET: 123 456 789 00012",
                    FontFactory.getFont(FontFactory.HELVETICA, 10));
            societe.setAlignment(Element.ALIGN_LEFT);
            document.add(societe);

            // Numéro et dates
            addEspace(document, 20);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);

            infoTable.addCell(createCell("N° FACTURE:", true));
            infoTable.addCell(createCell(facture.getNumeroFacture(), false));

            infoTable.addCell(createCell("DATE FACTURE:", true));
            infoTable.addCell(createCell(facture.getDateFacturation().format(DATE_FORMATTER), false));

            infoTable.addCell(createCell("DATE ÉCHÉANCE:", true));
            infoTable.addCell(createCell(facture.getDateEcheance().format(DATE_FORMATTER), false));

            infoTable.addCell(createCell("STATUT:", true));
            infoTable.addCell(createCell(facture.getStatut().toString(), false));

            document.add(infoTable);

            addEspace(document, 20);

            // Client
            Paragraph clientTitre = new Paragraph("CLIENT",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            document.add(clientTitre);

            String clientInfo = String.format("%s %s\n%s\n%s %s\n%s",
                    facture.getClient().getName(),
                    facture.getClient().getFullname(),
                    facture.getAdresseFacturation(),
                    facture.getCodePostalFacturation(),
                    facture.getVilleFacturation(),
                    facture.getPaysFacturation());

            document.add(new Paragraph(clientInfo));

            addEspace(document, 20);

            // Tableau des lignes
            Paragraph lignesTitre = new Paragraph("DÉTAIL DE LA FACTURE",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            document.add(lignesTitre);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 1, 2, 2, 2});

            // En-têtes du tableau
            table.addCell(createHeaderCell("DESCRIPTION"));
            table.addCell(createHeaderCell("QTÉ"));
            table.addCell(createHeaderCell("PRIX UNIT. HT"));
            table.addCell(createHeaderCell("TVA %"));
            table.addCell(createHeaderCell("MONTANT HT"));

            // Lignes
            for (LigneFacture ligne : facture.getLignes()) {
                table.addCell(createCell(ligne.getDescription(), false));
                table.addCell(createCell(ligne.getQuantite().toString(), false));
                table.addCell(createCell(String.format("%.2f €", ligne.getPrixUnitaireHT()), false));
                table.addCell(createCell(String.format("%.1f %%", ligne.getTauxTVA()), false));
                table.addCell(createCell(String.format("%.2f €", ligne.getMontantTotalHT()), false));
            }

            document.add(table);

            addEspace(document, 20);

            // Total
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(50);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

            totalTable.addCell(createCell("SOUS-TOTAL HT:", true));
            totalTable.addCell(createCell(String.format("%.2f €", facture.getMontantHT()), false));

            totalTable.addCell(createCell("TVA (" + facture.getTauxTVA() + "%):", true));
            totalTable.addCell(createCell(String.format("%.2f €", facture.getMontantTVA()), false));

            totalTable.addCell(createCell("TOTAL TTC:", true));
            totalTable.addCell(createCell(String.format("%.2f €", facture.getMontantTTC()), false,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK)));

            document.add(totalTable);

            // Notes
            if (facture.getNotes() != null && !facture.getNotes().isEmpty()) {
                addEspace(document, 20);
                Paragraph notes = new Paragraph("Notes: " + facture.getNotes(),
                        FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
                document.add(notes);
            }

            // Pied de page
            addEspace(document, 40);
            Paragraph footer = new Paragraph("Merci pour votre confiance !\n" +
                    "Pour toute question, contactez-nous à contact@ecommerce.fr\n" +
                    "TVA intracommunautaire: FR12345678901",
                    FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage(), e);
        }
    }

    private PdfPCell createCell(String text, boolean bold) {
        return createCell(text, bold, FontFactory.getFont(FontFactory.HELVETICA, 10));
    }

    private PdfPCell createCell(String text, boolean bold, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderWidth(0.5f);
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell createHeaderCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        cell.setBackgroundColor(Color.DARK_GRAY);
        cell.setBorderWidth(0.5f);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private void addEspace(Document document, float espace) {
        document.add(new Paragraph(" "));
    }
}