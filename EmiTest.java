import java.util.List;

// Simple test runner (no external library needed).
public class EmiTest {
    static int passed = 0, failed = 0;

    static void check(String id, String desc, boolean ok, String actual) {
        System.out.printf("%-5s %-48s %-28s %s%n", id, desc, actual, ok ? "PASS" : "FAIL");
        if (ok) passed++; else failed++;
    }

    static boolean near(double a, double b) { return Math.abs(a - b) < 0.01; }

    static boolean throwsError(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    public static void main(String[] args) {
        Loan l1 = new Loan(500000, 8.5, 24);
        double e1 = EmiService.calculateEmi(l1);
        check("TC1", "EMI: Rs.5,00,000 @ 8.5% for 24 months", near(e1, 22727.84), String.format("%.2f", e1));

        Loan l2 = new Loan(100000, 12, 12);
        double e2 = EmiService.calculateEmi(l2);
        check("TC2", "EMI: Rs.1,00,000 @ 12% for 12 months", near(e2, 8884.88), String.format("%.2f", e2));

        Loan l3 = new Loan(120000, 0, 12);
        double e3 = EmiService.calculateEmi(l3);
        check("TC3", "Zero interest: Rs.1,20,000 for 12 months", near(e3, 10000.00), String.format("%.2f", e3));

        double ti = EmiService.totalInterest(l2);
        check("TC4", "Total interest for TC2 loan", near(ti, 6618.55), String.format("%.2f", ti));

        List<EmiService.Row> s = EmiService.schedule(l1);
        check("TC5", "Schedule has 24 rows", s.size() == 24, String.valueOf(s.size()));
        check("TC6", "Final balance is zero", near(s.get(23).balance(), 0), String.format("%.2f", s.get(23).balance()));
        double sumP = s.stream().mapToDouble(EmiService.Row::principalPart).sum();
        check("TC7", "Sum of principal parts = loan amount", near(sumP, 500000), String.format("%.2f", sumP));

        check("TC8", "Negative amount rejected", throwsError(() -> new Loan(-1000, 8, 12)), "exception");
        check("TC9", "Zero tenure rejected", throwsError(() -> new Loan(1000, 8, 0)), "exception");
        check("TC10", "Negative rate rejected", throwsError(() -> new Loan(1000, -5, 12)), "exception");

        System.out.printf("%nPassed: %d  Failed: %d%n", passed, failed);
    }
}
