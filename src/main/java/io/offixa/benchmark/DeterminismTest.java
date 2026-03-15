package io.offixa.benchmark;

import io.offixa.benchmark.openpdf.OpenPdfBenchmark;
import io.offixa.benchmark.pdfbox.PdfBoxBenchmark;
import io.offixa.benchmark.pdfixa.PdfixaBenchmark;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DeterminismTest {

    public static void main(String[] args) {
        DeterminismTest test = new DeterminismTest();

        PdfixaBenchmark pdfixa = new PdfixaBenchmark();
        test.printResult("PDFixa",  pdfixa.generateDocument(), pdfixa.generateDocument());

        PdfBoxBenchmark pdfBox = new PdfBoxBenchmark();
        test.printResult("PDFBox",  pdfBox.generateDocument(), pdfBox.generateDocument());

        // Temporarily disabled until iText license is installed.
        // ITextBenchmark iText = new ITextBenchmark();
        // test.printResult("IText", iText.generateDocument(), iText.generateDocument());

        OpenPdfBenchmark openPdf = new OpenPdfBenchmark();
        test.printResult("OpenPDF", openPdf.generateDocument(), openPdf.generateDocument());
    }

    public boolean isDeterministic(byte[] a, byte[] b) {
        return sha256Hex(a).equals(sha256Hex(b));
    }

    private void printResult(String label, byte[] a, byte[] b) {
        System.out.println(label + " deterministic: " + isDeterministic(a, b));
        System.out.println(label + " hash #1: " + sha256Hex(a));
        System.out.println(label + " hash #2: " + sha256Hex(b));
    }

    private String sha256Hex(byte[] input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input);
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }
}
