package io.offixa.benchmark.pdfbox;

import io.offixa.benchmark.scenarios.InvoiceScenario;
import io.offixa.benchmark.scenarios.InvoiceScenario.LineItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PdfBoxBenchmark {

    public byte[] generateDocument() {
        return generateInvoice(InvoiceScenario.sample());
    }

    public byte[] generateInvoice(InvoiceScenario scenario) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold    = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            float left = 50f;
            float right = 545f;
            float y = 790f;
            float rowHeight = 20f;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                // Header
                text(cs, bold, 18f, left, y, scenario.getCompanyName());
                text(cs, regular, 11f, 390f, y, scenario.getInvoiceNumber());
                y -= 16f;
                text(cs, regular, 11f, 390f, y, scenario.getInvoiceDate().toString());

                y -= 28f;
                text(cs, bold, 20f, 220f, y, "INVOICE");

                y -= 26f;
                line(cs, left, y, right, 0.5f);

                // Customer section
                y -= 24f;
                text(cs, bold, 12f, left, y, "Customer:");
                y -= 16f;
                text(cs, regular, 11f, left, y, scenario.getCustomerName());

                y -= 24f;
                line(cs, left, y, right, 0.5f);

                // Table
                float colDescription = left;
                float colQty = 320f;
                float colPrice = 390f;
                float colTotal = 470f;

                y -= rowHeight;
                text(cs, bold, 11f, colDescription, y, "Description");
                text(cs, bold, 11f, colQty, y, "Qty");
                text(cs, bold, 11f, colPrice, y, "Price");
                text(cs, bold, 11f, colTotal, y, "Total");

                y -= 6f;
                line(cs, left, y, right, 0.5f);

                for (LineItem item : scenario.getItems()) {
                    y -= rowHeight;
                    text(cs, regular, 11f, colDescription, y, item.getDescription());
                    text(cs, regular, 11f, colQty, y, String.valueOf(item.getQuantity()));
                    text(cs, regular, 11f, colPrice, y, money(item.getPrice()));
                    text(cs, regular, 11f, colTotal, y, money(item.lineTotal()));
                }

                y -= 8f;
                line(cs, left, y, right, 0.5f);

                // Totals
                y -= rowHeight;
                text(cs, regular, 11f, colPrice, y, "Subtotal");
                text(cs, regular, 11f, colTotal, y, money(scenario.subtotal()));

                y -= 16f;
                text(cs, regular, 11f, colPrice, y, "Tax");
                text(cs, regular, 11f, colTotal, y, money(scenario.tax()));

                y -= 6f;
                line(cs, colPrice, y, right, 0.5f);

                y -= 16f;
                text(cs, bold, 12f, colPrice, y, "Total");
                text(cs, bold, 12f, colTotal, y, money(scenario.total()));
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("PDFBox invoice generation failed", e);
        }
    }

    private static void text(PDPageContentStream cs, PDType1Font font, float size,
                               float x, float y, String value) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(value);
        cs.endText();
    }

    private static void line(PDPageContentStream cs, float x1, float y,
                               float x2, float width) throws IOException {
        cs.setLineWidth(width);
        cs.moveTo(x1, y);
        cs.lineTo(x2, y);
        cs.stroke();
    }

    private static String money(double amount) {
        return String.format("$%,.2f", amount);
    }
}
