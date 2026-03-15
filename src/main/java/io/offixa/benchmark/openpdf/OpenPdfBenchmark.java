package io.offixa.benchmark.openpdf;

import io.offixa.benchmark.scenarios.InvoiceScenario;
import io.offixa.benchmark.scenarios.InvoiceScenario.LineItem;
import java.io.ByteArrayOutputStream;

public class OpenPdfBenchmark {

    public byte[] generateDocument() {
        return generateInvoice(InvoiceScenario.sample());
    }

    public byte[] generateInvoice(InvoiceScenario scenario) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        com.lowagie.text.Document doc = new com.lowagie.text.Document(
            com.lowagie.text.PageSize.A4, 0, 0, 0, 0);
        try {
            com.lowagie.text.pdf.PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(doc, baos);
            doc.open();

            com.lowagie.text.pdf.PdfContentByte canvas = writer.getDirectContent();
            com.lowagie.text.pdf.BaseFont regular = com.lowagie.text.pdf.BaseFont.createFont(
                com.lowagie.text.pdf.BaseFont.HELVETICA,
                com.lowagie.text.pdf.BaseFont.WINANSI,
                com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED
            );
            com.lowagie.text.pdf.BaseFont bold = com.lowagie.text.pdf.BaseFont.createFont(
                com.lowagie.text.pdf.BaseFont.HELVETICA_BOLD,
                com.lowagie.text.pdf.BaseFont.WINANSI,
                com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED
            );

            float left = 50f;
            float right = 545f;
            float y = 790f;
            float rowHeight = 20f;

            // Header
            addText(canvas, scenario.getCompanyName(), bold, 18, left, y, 220, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, scenario.getInvoiceNumber(), regular, 11, 390, y, 140, com.lowagie.text.Element.ALIGN_LEFT);
            y -= 16f;
            addText(canvas, scenario.getInvoiceDate().toString(), regular, 11, 390, y, 140, com.lowagie.text.Element.ALIGN_LEFT);

            y -= 28f;
            addText(canvas, "INVOICE", bold, 20, 220, y, 140, com.lowagie.text.Element.ALIGN_CENTER);

            y -= 26f;
            drawLine(canvas, left, y, right, y);

            // Customer section
            y -= 24f;
            addText(canvas, "Customer:", bold, 12, left, y, 120, com.lowagie.text.Element.ALIGN_LEFT);
            y -= 16f;
            addText(canvas, scenario.getCustomerName(), regular, 11, left, y, 240, com.lowagie.text.Element.ALIGN_LEFT);

            y -= 24f;
            drawLine(canvas, left, y, right, y);

            // Table
            float colDescription = left;
            float colQty = 320f;
            float colPrice = 390f;
            float colTotal = 470f;

            y -= rowHeight;
            addText(canvas, "Description", bold, 11, colDescription, y, 220, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, "Qty", bold, 11, colQty, y, 50, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, "Price", bold, 11, colPrice, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, "Total", bold, 11, colTotal, y, 60, com.lowagie.text.Element.ALIGN_LEFT);

            y -= 6f;
            drawLine(canvas, left, y, right, y);

            for (LineItem item : scenario.getItems()) {
                y -= rowHeight;
                addText(canvas, item.getDescription(), regular, 11, colDescription, y, 220, com.lowagie.text.Element.ALIGN_LEFT);
                addText(canvas, String.valueOf(item.getQuantity()), regular, 11, colQty, y, 50, com.lowagie.text.Element.ALIGN_LEFT);
                addText(canvas, money(item.getPrice()), regular, 11, colPrice, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
                addText(canvas, money(item.lineTotal()), regular, 11, colTotal, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
            }

            y -= 8f;
            drawLine(canvas, left, y, right, y);

            // Totals
            y -= rowHeight;
            addText(canvas, "Subtotal", regular, 11, colPrice, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, money(scenario.subtotal()), regular, 11, colTotal, y, 70, com.lowagie.text.Element.ALIGN_LEFT);

            y -= 16f;
            addText(canvas, "Tax", regular, 11, colPrice, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, money(scenario.tax()), regular, 11, colTotal, y, 70, com.lowagie.text.Element.ALIGN_LEFT);

            y -= 6f;
            drawLine(canvas, colPrice, y, right, y);

            y -= 16f;
            addText(canvas, "Total", bold, 12, colPrice, y, 60, com.lowagie.text.Element.ALIGN_LEFT);
            addText(canvas, money(scenario.total()), bold, 12, colTotal, y, 70, com.lowagie.text.Element.ALIGN_LEFT);

        } catch (Exception e) {
            throw new RuntimeException("OpenPDF invoice generation failed", e);
        } finally {
            doc.close();
        }
        return baos.toByteArray();
    }

    private static void addText(com.lowagie.text.pdf.PdfContentByte canvas,
                                String text,
                                com.lowagie.text.pdf.BaseFont font,
                                float size,
                                float x,
                                float y,
                                float width,
                                int alignment) throws com.lowagie.text.DocumentException {
        com.lowagie.text.pdf.ColumnText ct = new com.lowagie.text.pdf.ColumnText(canvas);
        ct.setSimpleColumn(x, y, x + width, y + size + 4);
        ct.setAlignment(alignment);
        ct.setLeading(size);
        ct.addText(new com.lowagie.text.Phrase(text, new com.lowagie.text.Font(font, size)));
        ct.go();
    }

    private static void drawLine(com.lowagie.text.pdf.PdfContentByte canvas,
                                 float x1, float y1, float x2, float y2) {
        canvas.setLineWidth(0.5f);
        canvas.moveTo(x1, y1);
        canvas.lineTo(x2, y2);
        canvas.stroke();
    }

    private static String money(double amount) {
        return String.format("$%,.2f", amount);
    }
}
