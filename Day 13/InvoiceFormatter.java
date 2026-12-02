
import java.util.*;

// Task 1: InvoiceLine class
final class InvoiceLine {

    private final String itemName;
    private final int quantity;
    private final double price;

    InvoiceLine(String itemName, int quantity, double price) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
    }

    public double getAmount() {
        return quantity * price;
    }

    @Override
    public String toString() {
        return String.format("%-20s %5d %10.2f %12.2f",
                itemName, quantity, price, getAmount());
    }
}

// Invoice base class
class Invoice {

    // Task 4: Static and final
    static int invoiceCount;

    static final double TAX_RATE;

    static {
        invoiceCount = 0;
        TAX_RATE = 0.18;
    }

    private final int invoiceNumber;
    private final String customerName;

    protected List<InvoiceLine> items;

    Invoice(int invoiceNumber, String customerName) {
        this.invoiceNumber = invoiceNumber;
        this.customerName = customerName;
        this.items = new ArrayList<>();
        invoiceCount++;
    }

    public void addItem(InvoiceLine item) {
        items.add(item);
    }

    public double calculateSubtotal() {
        double total = 0;

        for (InvoiceLine item : items) {
            total += item.getAmount();
        }

        return total;
    }

    // Final method cannot be overridden
    public final double calculateTax() {
        return calculateSubtotal() * TAX_RATE;
    }

    public double calculateTotal() {
        return calculateSubtotal() + calculateTax();
    }

    // Task 3: toString() overriding
    @Override
    public String toString() {
        return "Invoice No: " + invoiceNumber
                + ", Customer: " + customerName
                + ", Total: " + calculateTotal();
    }

    public int getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getCustomerName() {
        return customerName;
    }
}

// Retail Invoice
class RetailInvoice extends Invoice {

    RetailInvoice(int invoiceNumber, String customerName) {
        super(invoiceNumber, customerName);
    }
}

// Corporate Invoice
class CorporateInvoice extends Invoice {

    private final String gstNumber;

    CorporateInvoice(int invoiceNumber, String customerName,
                     String gstNumber) {
        super(invoiceNumber, customerName);
        this.gstNumber = gstNumber;
    }

    public String getGstNumber() {
        return gstNumber;
    }
}

// Main class
public class InvoiceFormatter {

    // Task 2: Generate formatted invoice
    public static String generateInvoice(Invoice invoice) {

        StringBuilder sb = new StringBuilder();

        // Text Block
        String heading = """
                ==============================================
                         INVOICE DETAILS
                ==============================================
                """;

        sb.append(heading);

        sb.append(String.format("Invoice Number : %d%n",
                invoice.getInvoiceNumber()));

        sb.append(String.format("Customer Name  : %s%n",
                invoice.getCustomerName()));

        sb.append("----------------------------------------------\n");

        sb.append(String.format("%-20s %5s %10s %12s%n",
                "Item", "Qty", "Price", "Amount"));

        sb.append("-".repeat(50)).append("\n");

        for (InvoiceLine item : invoice.items) {
            sb.append(item.toString()).append("\n");
        }

        sb.append("-".repeat(50)).append("\n");

        sb.append(String.format("Subtotal : Rs. %.2f%n",
                invoice.calculateSubtotal()));

        sb.append(String.format("Tax (18%%): Rs. %.2f%n",
                invoice.calculateTax()));

        sb.append(String.format("Total    : Rs. %.2f%n",
                invoice.calculateTotal()));

        sb.append("==============================================\n");

        return sb.toString();
    }

    // Task 5: Pattern matching
    public static void printInvoice(Invoice invoice) {

        if (invoice instanceof RetailInvoice retail) {

            System.out.println("RETAIL CUSTOMER INVOICE");
            System.out.println(generateInvoice(retail));

        } else if (invoice instanceof CorporateInvoice corporate) {

            System.out.println("CORPORATE TAX INVOICE");
            System.out.println("GST Number: " + corporate.getGstNumber());

            System.out.println(generateInvoice(corporate));
        }
    }

    // Task 1: Compare String, StringBuilder and StringBuffer
    public static void performanceTest() {

        int count = 1000;

        // String concatenation
        long start = System.nanoTime();

        String str = "";

        for (int i = 1; i <= count; i++) {
            str += "Item " + i + "\n";
        }

        long stringTime = System.nanoTime() - start;

        // StringBuilder
        start = System.nanoTime();

        StringBuilder sb = new StringBuilder();

        for (int i = 1; i <= count; i++) {
            sb.append("Item ").append(i).append("\n");
        }

        long builderTime = System.nanoTime() - start;

        // StringBuffer
        start = System.nanoTime();

        StringBuffer buffer = new StringBuffer();

        for (int i = 1; i <= count; i++) {
            buffer.append("Item ").append(i).append("\n");
        }

        long bufferTime = System.nanoTime() - start;

        System.out.println("\nPERFORMANCE COMPARISON");
        System.out.println("String Time        : " + stringTime + " ns");
        System.out.println("StringBuilder Time : " + builderTime + " ns");
        System.out.println("StringBuffer Time  : " + bufferTime + " ns");

        System.out.println("String Length      : " + str.length());
        System.out.println("Builder Length     : " + sb.length());
        System.out.println("Buffer Length      : " + buffer.length());
    }

    public static void main(String[] args) {

        // Creating Retail Invoice
        RetailInvoice retail = new RetailInvoice(101, "Arun");

        retail.addItem(new InvoiceLine("Laptop", 1, 50000));
        retail.addItem(new InvoiceLine("Mouse", 2, 500));

        // Creating Corporate Invoice
        CorporateInvoice corporate =
                new CorporateInvoice(102, "ABC Company", "GST123456");

        corporate.addItem(new InvoiceLine("Desktop", 2, 40000));
        corporate.addItem(new InvoiceLine("Keyboard", 5, 800));

        // Display invoices
        printInvoice(retail);
        printInvoice(corporate);

        // Task 3: Logging using toString()
        System.out.println("INVOICE LOG");
        System.out.println(retail);

        // Task 4: Static variable
        System.out.println("\nTotal Invoices Created: "
                + Invoice.invoiceCount);

        // Task 1: Performance comparison
        performanceTest();
    }
}
