// Object-Oriented paradigm: Loan encapsulates its data and validates itself.
public class Loan {
    private final double principal;   // loan amount in Rs.
    private final double annualRate;  // interest rate in % per year
    private final int months;         // tenure in months

    public Loan(double principal, double annualRate, int months) {
        if (principal <= 0) throw new IllegalArgumentException("Loan amount must be greater than 0");
        if (annualRate < 0) throw new IllegalArgumentException("Interest rate cannot be negative");
        if (months <= 0) throw new IllegalArgumentException("Tenure must be at least 1 month");
        this.principal = principal;
        this.annualRate = annualRate;
        this.months = months;
    }

    public double getPrincipal()  { return principal; }
    public double getAnnualRate() { return annualRate; }
    public int getMonths()        { return months; }
    public double getMonthlyRate(){ return annualRate / 12 / 100; }
}
