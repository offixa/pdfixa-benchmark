package io.offixa.benchmark;

import io.offixa.benchmark.openpdf.OpenPdfBenchmark;
import io.offixa.benchmark.pdfbox.PdfBoxBenchmark;
import io.offixa.benchmark.pdfixa.PdfixaBenchmark;
import io.offixa.benchmark.scenarios.InvoiceScenario;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5)
@Measurement(iterations = 10)
@Fork(1)
public class DocumentBenchmark {

    private final PdfixaBenchmark pdfixaBenchmark = new PdfixaBenchmark();
    // Temporarily disabled until iText license is installed.
    // private final ITextBenchmark iTextBenchmark = new ITextBenchmark();
    private final PdfBoxBenchmark pdfBoxBenchmark = new PdfBoxBenchmark();
    private final OpenPdfBenchmark openPdfBenchmark = new OpenPdfBenchmark();
    private InvoiceScenario scenario;

    @Setup
    public void setup() {
        scenario = InvoiceScenario.sample();
    }

    @Benchmark
    public byte[] benchmarkPdfixaInvoice() {
        return pdfixaBenchmark.generateInvoice(scenario);
    }

    // Temporarily disabled until iText license is installed.
    // @Benchmark
    // public byte[] benchmarkITextInvoice() {
    //     return iTextBenchmark.generateInvoice(scenario);
    // }

    @Benchmark
    public byte[] benchmarkPdfBoxInvoice() {
        return pdfBoxBenchmark.generateInvoice(scenario);
    }

    @Benchmark
    public byte[] benchmarkOpenPdfInvoice() {
        return openPdfBenchmark.generateInvoice(scenario);
    }
}
