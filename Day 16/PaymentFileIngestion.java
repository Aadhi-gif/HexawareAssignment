
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class PaymentFileIngestion {

    static final String INPUT_FILE = "payments.csv";
    static final String OUTPUT_FILE = "processed_payments.csv";
    static final String AUDIT_FILE = "audit.log";
    static final String SUMMARY_FILE = "error_summary.txt";

    // Payment class
    static class Payment {
        String paymentId;
        String customer;
        String paymentMode;
        double amount;
        String status;

        Payment(String paymentId, String customer,
                String paymentMode, double amount,
                String status) {

            this.paymentId = paymentId;
            this.customer = customer;
            this.paymentMode = paymentMode;
            this.amount = amount;
            this.status = status;
        }

        String toCSV() {
            return paymentId + "," + customer + ","
                    + paymentMode + "," + amount + ","
                    + status;
        }

        String getPaymentMode() {
            return paymentMode;
        }
    }

    // Failure class
    static class Failure {
        String errorType;
        String message;

        Failure(String errorType, String message) {
            this.errorType = errorType;
            this.message = message;
        }

        String getErrorType() {
            return errorType;
        }
    }

    // Task 3: Custom exception hierarchy

    static class PaymentException extends Exception {
        PaymentException(String message) {
            super(message);
        }

        PaymentException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ValidationException extends PaymentException {
        ValidationException(String message) {
            super(message);
        }

        ValidationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class InvalidAmountException extends ValidationException {
        InvalidAmountException(String message) {
            super(message);
        }

        InvalidAmountException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class ReconciliationException extends PaymentException {
        ReconciliationException(String message) {
            super(message);
        }
    }

    // Custom BufferedReader to display closing order
    static class AuditReader extends BufferedReader {

        AuditReader(Reader reader) {
            super(reader);
        }

        @Override
        public void close() throws IOException {
            System.out.println("BufferedReader closed");
            super.close();
        }
    }

    // Task 2: AutoCloseable audit writer
    static class AuditWriter implements AutoCloseable {

        private BufferedWriter writer;

        AuditWriter(String fileName) throws IOException {
            writer = Files.newBufferedWriter(
                    Paths.get(fileName));
        }

        void write(String message) throws IOException {
            writer.write(message);
            writer.newLine();
        }

        @Override
        public void close() throws IOException {
            System.out.println("AuditWriter closed");
            writer.close();
        }
    }

    // Generate 200 sample payment records
    static void generateCSV() throws IOException {

        BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(INPUT_FILE));

        writer.write(
            "paymentId,customer,paymentMode,amount,status"
        );
        writer.newLine();

        String[] modes = {
            "UPI", "CARD", "NETBANKING", "CASH"
        };

        for (int i = 1; i <= 200; i++) {

            String id = String.format("P%03d", i);
            String mode = modes[(i - 1) % 4];

            String amount = String.valueOf(500 + i * 100);

            // Invalid numeric amount
            if (i % 25 == 0) {
                amount = "ABC";
            }

            // Negative amount
            else if (i % 17 == 0) {
                amount = "-500";
            }

            // Invalid payment mode
            if (i == 77) {
                mode = "CRYPTO";
            }

            // Duplicate payment ID
            if (i == 152) {
                id = "P149";
            }

            writer.write(
                id + ",Customer" + i + ","
                + mode + "," + amount + ",SUCCESS"
            );

            writer.newLine();
        }

        writer.close();

        System.out.println("200 payment records generated.");
    }

    // Parse and validate payment record
    static Payment parsePayment(
            String line,
            Set<String> paymentIds)
            throws PaymentException {

        String[] data = line.split(",", -1);

        if (data.length != 5) {
            throw new ValidationException(
                "Invalid CSV structure"
            );
        }

        String id = data[0].trim();
        String customer = data[1].trim();
        String mode = data[2].trim();
        String amountText = data[3].trim();
        String status = data[4].trim();

        // Validate payment ID
        if (id.isEmpty()) {
            throw new ValidationException(
                "Payment ID is missing"
            );
        }

        // Validate payment mode
        List<String> validModes = Arrays.asList(
            "UPI", "CARD", "NETBANKING", "CASH"
        );

        if (!validModes.contains(mode)) {
            throw new ValidationException(
                "Invalid payment mode: " + mode
            );
        }

        // Check duplicate payment ID
        if (paymentIds.contains(id)) {
            throw new ReconciliationException(
                "Duplicate payment ID: " + id
            );
        }

        double amount;

        // Handle NumberFormatException
        try {
            amount = Double.parseDouble(amountText);
        }
        catch (NumberFormatException e) {

            // Chain the original exception
            throw new InvalidAmountException(
                "Invalid numeric amount: " + amountText,
                e
            );
        }

        // Custom checked exception
        if (amount <= 0) {
            throw new InvalidAmountException(
                "Amount must be greater than zero"
            );
        }

        paymentIds.add(id);

        return new Payment(
            id, customer, mode, amount, status
        );
    }

    public static void main(String[] args) {

        List<Payment> validPayments = new ArrayList<>();
        List<Failure> failures = new ArrayList<>();

        Set<String> paymentIds = new HashSet<>();

        try {

            // Task 2: Try-with-resources
            // Resources close in reverse order
            generateCSV();
            try (
                BufferedReader reader = new AuditReader(
                    Files.newBufferedReader(
                        Paths.get(INPUT_FILE)
                    )
                );

                AuditWriter audit = new AuditWriter(
                    AUDIT_FILE
                )
            ) {

                // Skip CSV header
                String line = reader.readLine();

                int rowNumber = 1;

                while ((line = reader.readLine()) != null) {

                    rowNumber++;

                    try {

                        Payment payment = parsePayment(
                            line, paymentIds
                        );

                        validPayments.add(payment);

                        audit.write(
                            "Row " + rowNumber
                            + " processed successfully"
                        );

                    }

                    // Correct exception catch order
                    catch (InvalidAmountException e) {

                        String type =
                            e.getCause() instanceof NumberFormatException
                            ? "NumberFormatException (wrapped)"
                            : "InvalidAmountException";

                        failures.add(
                            new Failure(type, e.getMessage())
                        );

                        audit.write(
                            "Row " + rowNumber
                            + " failed: " + e.getMessage()
                        );
                    }

                    catch (ValidationException e) {

                        failures.add(
                            new Failure(
                                "ValidationException",
                                e.getMessage()
                            )
                        );

                        audit.write(
                            "Row " + rowNumber
                            + " failed: " + e.getMessage()
                        );
                    }

                    catch (ReconciliationException e) {

                        failures.add(
                            new Failure(
                                "ReconciliationException",
                                e.getMessage()
                            )
                        );

                        audit.write(
                            "Row " + rowNumber
                            + " failed: " + e.getMessage()
                        );
                    }

                    catch (PaymentException e) {

                        failures.add(
                            new Failure(
                                "PaymentException",
                                e.getMessage()
                            )
                        );

                        audit.write(
                            "Row " + rowNumber
                            + " failed: " + e.getMessage()
                        );
                    }
                }
            }

            // Write valid payments to output CSV
            try (BufferedWriter writer =
                    Files.newBufferedWriter(
                        Paths.get(OUTPUT_FILE))) {

                writer.write(
                    "paymentId,customer,paymentMode,amount,status"
                );

                writer.newLine();

                for (Payment p : validPayments) {
                    writer.write(p.toCSV());
                    writer.newLine();
                }
            }

            // Task 5: Count failures by error type
            Map<String, Long> failureCount =
                failures.stream()
                    .collect(Collectors.groupingBy(
                        Failure::getErrorType,
                        Collectors.counting()
                    ));

            // Task 5: Total amount per payment mode
            Map<String, Double> totalAmount =
                validPayments.stream()
                    .collect(Collectors.groupingBy(
                        Payment::getPaymentMode,
                        LinkedHashMap::new,
                        Collectors.summingDouble(
                            p -> p.amount
                        )
                    ));

            // Display results
            System.out.println("\n===== PAYMENT REPORT =====");

            System.out.println(
                "Total input records: 200"
            );

            System.out.println(
                "Valid payments: " + validPayments.size()
            );

            System.out.println(
                "Failed payments: " + failures.size()
            );

            System.out.println(
                "\nFailure count by error type:"
            );

            failureCount.forEach(
                (type, count) ->
                    System.out.println(type + " : " + count)
            );

            System.out.println(
                "\nTotal amount per payment mode:"
            );

            totalAmount.forEach(
                (mode, amount) ->
                    System.out.println(
                        mode + " : Rs. " + amount
                    )
            );

            // Create error summary report
            try (BufferedWriter writer =
                    Files.newBufferedWriter(
                        Paths.get(SUMMARY_FILE))) {

                writer.write("PAYMENT ERROR SUMMARY");
                writer.newLine();

                writer.write(
                    "Total input records: 200"
                );
                writer.newLine();

                writer.write(
                    "Valid payments: " + validPayments.size()
                );
                writer.newLine();

                writer.write(
                    "Failed payments: " + failures.size()
                );
                writer.newLine();

                writer.newLine();

                writer.write("FAILURES BY ERROR TYPE");
                writer.newLine();

                failureCount.forEach((type, count) -> {
                    try {
                        writer.write(type + " : " + count);
                        writer.newLine();
                    }
                    catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });

                writer.newLine();

                writer.write("TOTAL AMOUNT PER PAYMENT MODE");
                writer.newLine();

                totalAmount.forEach((mode, amount) -> {
                    try {
                        writer.write(
                            mode + " : Rs. " + amount
                        );
                        writer.newLine();
                    }
                    catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
            }

            System.out.println(
                "\nAll reports generated successfully."
            );

        }
        catch (IOException e) {

            System.out.println(
                "File handling error: " + e.getMessage()
            );
        }
    }
}
