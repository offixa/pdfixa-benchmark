package io.offixa.benchmark.itext;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import io.offixa.benchmark.scenarios.InvoiceScenario;
import io.offixa.benchmark.scenarios.InvoiceScenario.LineItem;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ITextBenchmark {

    public byte[] generateDocument() {
        return generateInvoice(InvoiceScenario.sample());
    }

    public byte[] generateInvoice(InvoiceScenario scenario) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Document doc = new Document(new PdfDocument(new PdfWriter(baos)), PageSize.A4)) {
            PdfDocument pdfDocument = doc.getPdfDocument();
            pdfDocument.addNewPage();
            doc.setMargins(0, 0, 0, 0);

            PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfCanvas canvas = new PdfCanvas(pdfDocument.getFirstPage());

            float left = 50f;
            float right = 545f;
            float y = 790f;
            float rowHeight = 20f;

            // Header
            addText(doc, scenario.getCompanyName(), bold, 18, left, y, 220, TextAlignment.LEFT);
            addText(doc, scenario.getInvoiceNumber(), regular, 11, 390, y, 140, TextAlignment.LEFT);
            y -= 16f;
            addText(doc, scenario.getInvoiceDate().toString(), regular, 11, 390, y, 140, TextAlignment.LEFT);

            y -= 28f;
            addText(doc, "INVOICE", bold, 20, 220, y, 140, TextAlignment.CENTER);

            y -= 26f;
            drawLine(canvas, left, y, right, y);

            // Customer section
            y -= 24f;
            addText(doc, "Customer:", bold, 12, left, y, 120, TextAlignment.LEFT);
            y -= 16f;
            addText(doc, scenario.getCustomerName(), regular, 11, left, y, 240, TextAlignment.LEFT);

            y -= 24f;
            drawLine(canvas, left, y, right, y);

            // Table
            float colDescription = left;
            float colQty = 320f;
            float colPrice = 390f;
            float colTotal = 470f;

            y -= rowHeight;
            addText(doc, "Description", bold, 11, colDescription, y, 220, TextAlignment.LEFT);
            addText(doc, "Qty", bold, 11, colQty, y, 50, TextAlignment.LEFT);
            addText(doc, "Price", bold, 11, colPrice, y, 60, TextAlignment.LEFT);
            addText(doc, "Total", bold, 11, colTotal, y, 60, TextAlignment.LEFT);

            y -= 6f;
            drawLine(canvas, left, y, right, y);

            for (LineItem item : scenario.getItems()) {
                y -= rowHeight;
                addText(doc, item.getDescription(), regular, 11, colDescription, y, 220, TextAlignment.LEFT);
                addText(doc, String.valueOf(item.getQuantity()), regular, 11, colQty, y, 50, TextAlignment.LEFT);
                addText(doc, money(item.getPrice()), regular, 11, colPrice, y, 60, TextAlignment.LEFT);
                addText(doc, money(item.lineTotal()), regular, 11, colTotal, y, 60, TextAlignment.LEFT);
            }

            y -= 8f;
            drawLine(canvas, left, y, right, y);

            // Totals
            y -= rowHeight;
            addText(doc, "Subtotal", regular, 11, colPrice, y, 60, TextAlignment.LEFT);
            addText(doc, money(scenario.subtotal()), regular, 11, colTotal, y, 70, TextAlignment.LEFT);

            y -= 16f;
            addText(doc, "Tax", regular, 11, colPrice, y, 60, TextAlignment.LEFT);
            addText(doc, money(scenario.tax()), regular, 11, colTotal, y, 70, TextAlignment.LEFT);

            y -= 6f;
            drawLine(canvas, colPrice, y, right, y);

            y -= 16f;
            addText(doc, "Total", bold, 12, colPrice, y, 60, TextAlignment.LEFT);
            addText(doc, money(scenario.total()), bold, 12, colTotal, y, 70, TextAlignment.LEFT);

        } catch (IOException e) {
            throw new RuntimeException("iText invoice generation failed", e);
        }
        return baos.toByteArray();
    }

    private static void addText(Document doc, String text, PdfFont font, float size,
                                float x, float y, float width, TextAlignment alignment) {
        doc.add(new Paragraph(text)
            .setFont(font)
            .setFontSize(size)
            .setMargin(0)
            .setMultipliedLeading(1)
            .setTextAlignment(alignment)
            .setFixedPosition(x, y, width));
    }

    private static void drawLine(PdfCanvas canvas, float x1, float y1, float x2, float y2) {
        canvas.setLineWidth(0.5f);
        canvas.moveTo(x1, y1);
        canvas.lineTo(x2, y2);
        canvas.stroke();
    }

    private static String money(double amount) {
        return String.format("$%,.2f", amount);
    }
}
