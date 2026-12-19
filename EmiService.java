import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// Procedural + Functional paradigms: pure functions with no side effects.
public class EmiService {

    // One row of the repayment (amortization) schedule.
    public record Row(int month, double emi, double interest, double principalPart, double balance) {}

    // Procedural: step-by-step EMI formula  EMI = P * r * (1+r)^n / ((1+r)^n - 1)
    public static double calculateEmi(Loan loan) {
        double p = loan.getPrincipal();
        double r = loan.getMonthlyRate();
        int n = loan.getMonths();
        if (r == 0) return p / n;              // zero-interest loan
        double factor = Math.pow(1 + r, n);
        return p * r * factor / (factor - 1);
    }

    public static double totalPayment(Loan loan) {
        return calculateEmi(loan) * loan.getMonths();
    }

    public static double totalInterest(Loan loan) {
        return totalPayment(loan) - loan.getPrincipal();
    }

    // Functional: schedule built with streams and lambdas (no loops, no mutation).
    // Balance after k months = P(1+r)^k - EMI * ((1+r)^k - 1) / r
    public static List<Row> schedule(Loan loan) {
        double emi = calculateEmi(loan);
        double p = loan.getPrincipal();
        double r = loan.getMonthlyRate();
        return IntStream.rangeClosed(1, loan.getMonths())
                .mapToObj(k -> {
                    double before = balanceAfter(p, r, emi, k - 1);
                    double interest = before * r;
                    double principalPart = emi - interest;
                    double after = Math.max(0, balanceAfter(p, r, emi, k));
                    return new Row(k, emi, interest, principalPart, after);
                })
                .collect(Collectors.toList());
    }

    private static double balanceAfter(double p, double r, double emi, int k) {
        if (r == 0) return p - emi * k;
        double g = Math.pow(1 + r, k);
        return p * g - emi * (g - 1) / r;
    }
}
