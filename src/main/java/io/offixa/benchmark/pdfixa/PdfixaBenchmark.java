package io.offixa.benchmark.pdfixa;

import io.offixa.benchmark.scenarios.InvoiceScenario;
import io.offixa.benchmark.scenarios.InvoiceScenario.LineItem;
import io.offixa.pdfixa.core.content.ContentStream;
import io.offixa.pdfixa.core.document.PdfDocument;
import io.offixa.pdfixa.core.document.PdfPage;
import io.offixa.pdfixa.core.document.PdfPageSize;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PdfixaBenchmark {

    public byte[] generateDocument() {
        return generateInvoice(InvoiceScenario.sample());
    }

    public byte[] generateInvoice(InvoiceScenario scenario) {
        PdfDocument doc = new PdfDocument(PdfPageSize.A4);
        PdfPage page = doc.addPage();
        ContentStream content = page.getContent();

        double left = 50;
        double right = 545;
        double y = 790;
        double rowHeight = 20;

        // Header
        page.drawTextBox(left, y, 220, 18, "Helvetica-Bold", 18, scenario.getCompanyName());
        page.drawTextBox(390, y, 140, 14, "Helvetica", 11, scenario.getInvoiceNumber());
        y -= 16;
        page.drawTextBox(390, y, 140, 14, "Helvetica", 11, scenario.getInvoiceDate().toString());

        y -= 28;
        page.drawTextBox(220, y, 140, 20, "Helvetica-Bold", 20, "INVOICE");

        y -= 26;
        drawLine(content, left, y, right, y);

        // Customer section
        y -= 24;
        page.drawTextBox(left, y, 120, 14, "Helvetica-Bold", 12, "Customer:");
        y -= 16;
        page.drawTextBox(left, y, 240, 14, "Helvetica", 11, scenario.getCustomerName());

        y -= 24;
        drawLine(content, left, y, right, y);

        // Table
        double colDescription = left;
        double colQty = 320;
        double colPrice = 390;
        double colTotal = 470;

        y -= rowHeight;
        page.drawTextBox(colDescription, y, 220, 14, "Helvetica-Bold", 11, "Description");
        page.drawTextBox(colQty, y, 50, 14, "Helvetica-Bold", 11, "Qty");
        page.drawTextBox(colPrice, y, 60, 14, "Helvetica-Bold", 11, "Price");
        page.drawTextBox(colTotal, y, 60, 14, "Helvetica-Bold", 11, "Total");

        y -= 6;
        drawLine(content, left, y, right, y);

        for (LineItem item : scenario.getItems()) {
            y -= rowHeight;
            page.drawTextBox(colDescription, y, 220, 14, "Helvetica", 11, item.getDescription());
            page.drawTextBox(colQty, y, 50, 14, "Helvetica", 11, String.valueOf(item.getQuantity()));
            page.drawTextBox(colPrice, y, 60, 14, "Helvetica", 11, money(item.getPrice()));
            page.drawTextBox(colTotal, y, 60, 14, "Helvetica", 11, money(item.lineTotal()));
        }

        y -= 8;
        drawLine(content, left, y, right, y);

        // Totals
        y -= rowHeight;
        page.drawTextBox(colPrice, y, 60, 14, "Helvetica", 11, "Subtotal");
        page.drawTextBox(colTotal, y, 70, 14, "Helvetica", 11, money(scenario.subtotal()));

        y -= 16;
        page.drawTextBox(colPrice, y, 60, 14, "Helvetica", 11, "Tax");
        page.drawTextBox(colTotal, y, 70, 14, "Helvetica", 11, money(scenario.tax()));

        y -= 6;
        drawLine(content, colPrice, y, right, y);

        y -= 16;
        page.drawTextBox(colPrice, y, 60, 16, "Helvetica-Bold", 12, "Total");
        page.drawTextBox(colTotal, y, 70, 16, "Helvetica-Bold", 12, money(scenario.total()));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("PDFixa invoice generation failed", e);
        }
    }

    private static void drawLine(ContentStream content, double x1, double y1, double x2, double y2) {
        content.setLineWidth(0.5);
        content.moveTo(x1, y1);
        content.lineTo(x2, y2);
        content.stroke();
    }

    private static String money(double amount) {
        return String.format("$%,.2f", amount);
    }
}
