package io.offixa.benchmark.scenarios;

import java.time.LocalDate;
import java.util.List;

public class InvoiceScenario {

    private static final double TAX_RATE = 0.10;

    // -------------------------------------------------------------------------
    // Nested data class
    // -------------------------------------------------------------------------

    public static class LineItem {

        private final String description;
        private final int    quantity;
        private final double price;

        public LineItem(String description, int quantity, double price) {
            this.description = description;
            this.quantity    = quantity;
            this.price       = price;
        }

        public String getDescription() { return description; }
        public int    getQuantity()    { return quantity; }
        public double getPrice()       { return price; }
        public double lineTotal()      { return quantity * price; }
    }

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    private final String         companyName;
    private final String         customerName;
    private final String         invoiceNumber;
    private final LocalDate      invoiceDate;
    private final List<LineItem> items;

    public InvoiceScenario(String companyName,
                            String customerName,
                            String invoiceNumber,
                            LocalDate invoiceDate,
                            List<LineItem> items) {
        this.companyName   = companyName;
        this.customerName  = customerName;
        this.invoiceNumber = invoiceNumber;
        this.invoiceDate   = invoiceDate;
        this.items         = List.copyOf(items);
    }

    // -------------------------------------------------------------------------
    // Factory
    // -------------------------------------------------------------------------

    public static InvoiceScenario sample() {
        return new InvoiceScenario(
            "Acme Corporation",
            "John Doe",
            "INV-2024-001",
            LocalDate.of(2024, 1, 15),
            sampleItems()
        );
    }

    // -------------------------------------------------------------------------
    // Sample data
    // -------------------------------------------------------------------------

    public static List<LineItem> sampleItems() {
        return List.of(
            new LineItem("Web Design Services",   2, 500.00),
            new LineItem("Backend Development",   5, 300.00),
            new LineItem("UI/UX Consulting",      3, 250.00),
            new LineItem("Database Setup",        1, 400.00),
            new LineItem("API Integration",       4, 200.00),
            new LineItem("Testing & QA",          8, 150.00),
            new LineItem("DevOps Configuration",  2, 350.00),
            new LineItem("Documentation",         3, 100.00),
            new LineItem("Training Session",      1, 600.00),
            new LineItem("Support & Maintenance", 5, 120.00)
        );
    }

    // -------------------------------------------------------------------------
    // Calculations
    // -------------------------------------------------------------------------

    public double subtotal() {
        return items.stream().mapToDouble(LineItem::lineTotal).sum();
    }

    public double tax() {
        return subtotal() * TAX_RATE;
    }

    public double total() {
        return subtotal() + tax();
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String         getCompanyName()   { return companyName; }
    public String         getCustomerName()  { return customerName; }
    public String         getInvoiceNumber() { return invoiceNumber; }
    public LocalDate      getInvoiceDate()   { return invoiceDate; }
    public List<LineItem> getItems()         { return items; }
}
