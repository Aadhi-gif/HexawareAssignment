
package com.bank.loan;

public class LoanEligibilityApp {

    // Daily loan approval limit
    static final int DAILY_APPROVAL_LIMIT = 3;

    // Applicant details
    static class Applicant {
        int id;
        String name;
        int age;
        double income;
        double existingEMI;
        double requestedEMI;
        int creditScore;
        String employmentType;
        int existingLoans;

        Applicant(int id, String name, int age, double income,
                  double existingEMI, double requestedEMI,
                  int creditScore, String employmentType,
                  int existingLoans) {

            this.id = id;
            this.name = name;
            this.age = age;
            this.income = income;
            this.existingEMI = existingEMI;
            this.requestedEMI = requestedEMI;
            this.creditScore = creditScore;
            this.employmentType = employmentType;
            this.existingLoans = existingLoans;
        }
    }

    // Loan product details
    record LoanOffer(String product, double interestRate) {}

    // Enhanced switch expression with pattern matching
    static LoanOffer getLoanOffer(int score) {

        return switch (Integer.valueOf(score)) {

            case Integer s when s >= 750 ->
                    new LoanOffer("Premium Loan", 8.0);

            case Integer s when s >= 700 ->
                    new LoanOffer("Standard Loan", 10.0);

            case Integer s when s >= 650 ->
                    new LoanOffer("Basic Loan", 12.0);

            default ->
                    new LoanOffer("Not Eligible", 0.0);
        };
    }

    // Validate applicant details
    static boolean isValid(Applicant a) {

        if (a.age < 0 || a.age > 100) {
            return false;
        }

        if (a.income <= 0) {
            return false;
        }

        if (a.creditScore < 300 || a.creditScore > 900) {
            return false;
        }

        if (a.existingEMI < 0 || a.requestedEMI <= 0) {
            return false;
        }

        if (a.existingLoans < 0) {
            return false;
        }

        if (a.employmentType == null ||
            (!a.employmentType.equalsIgnoreCase("SALARIED") &&
             !a.employmentType.equalsIgnoreCase("SELF_EMPLOYED"))) {
            return false;
        }

        return true;
    }

    // Check loan eligibility
    static String checkEligibility(Applicant a) {

        // Rule 1: Age eligibility
        if (a.age >= 21 && a.age <= 60) {

            // Rule 2: Income to EMI ratio
            double ratio =
                    ((a.existingEMI + a.requestedEMI)
                    / a.income) * 100;

            if (ratio <= 40) {

                // Rule 3: Credit score
                if (a.creditScore >= 650) {

                    // Rule 4: Employment type
                    if (a.employmentType.equalsIgnoreCase("SALARIED")) {

                        // Rule 5: Existing loan limit
                        if (a.existingLoans <= 2) {
                            return "APPROVED";
                        }
                    }
                    else if (a.employmentType.equalsIgnoreCase("SELF_EMPLOYED")) {

                        if (a.creditScore >= 700 &&
                            a.existingLoans <= 2) {

                            return "APPROVED";
                        }
                    }
                }
            }
        }

        // Rule 6: Final decision
        return "REJECTED";
    }

    public static void main(String[] args) {

        // Create ten applicants
        var applicants = new Applicant[] {

            // Invalid applicants placed first to demonstrate continue
            new Applicant(107, "Gokul", 28, 0,
                    2000, 5000, 750, "SALARIED", 1),

            new Applicant(110, "Jeeva", -5, 40000,
                    2000, 5000, 700, "SALARIED", 1),

            new Applicant(101, "Arun", 25, 50000,
                    5000, 10000, 780, "SALARIED", 1),

            new Applicant(102, "Bala", 30, 40000,
                    5000, 8000, 720, "SALARIED", 2),

            new Applicant(103, "Charan", 45, 60000,
                    5000, 10000, 680, "SALARIED", 1),

            new Applicant(104, "David", 19, 45000,
                    3000, 5000, 750, "SALARIED", 1),

            new Applicant(105, "Ezhil", 35, 30000,
                    10000, 10000, 690, "SALARIED", 1),

            new Applicant(106, "Farhan", 40, 70000,
                    5000, 12000, 800, "SELF_EMPLOYED", 1),

            new Applicant(108, "Hari", 32, 55000,
                    5000, 10000, 740, "SALARIED", 3),

            new Applicant(109, "Ishan", 38, 80000,
                    5000, 15000, 760, "SALARIED", 1)
        };

        int approvedCount = 0;

        System.out.println("\n========== LOAN ELIGIBILITY REPORT ==========");

        System.out.printf("%-8s %-12s %-12s %-15s %-12s %-15s%n",
                "ID", "Name", "Score", "Loan Product",
                "Rate(%)", "Decision");

        System.out.println("--------------------------------------------------------------------------");

        // Process ten applicants
        for (var a : applicants) {

            // Stop when daily approval limit is reached
            if (approvedCount >= DAILY_APPROVAL_LIMIT) {
                System.out.println("\nDaily approval limit reached!");
                break;
            }

            // Skip invalid records
            if (!isValid(a)) {

                System.out.printf("%-8d %-12s %-12d %-15s %-12s %-15s%n",
                        a.id, a.name, a.creditScore,
                        "N/A", "N/A", "INVALID");

                continue;
            }

            // Get loan product based on credit score
            var offer = getLoanOffer(a.creditScore);

            // Final eligibility decision
            var decision = checkEligibility(a);

            // Increase approval count
            if (decision.equals("APPROVED")) {
                approvedCount++;
            }

            // Print applicant decision
            System.out.printf("%-8d %-12s %-12d %-15s %-12.2f %-15s%n",
                    a.id, a.name, a.creditScore,
                    offer.product(), offer.interestRate(), decision);
        }

        System.out.println("--------------------------------------------------------------------------");

        System.out.println("Total Approved Loans: " + approvedCount);
        System.out.println("Daily Approval Limit: " + DAILY_APPROVAL_LIMIT);
    }
}
