import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.function.Function;

// Event-driven paradigm: the GUI reacts to user events (button clicks).
public class EmiCalculatorGUI extends JFrame {

    private final JTextField amountField = new JTextField("500000", 12);
    private final JTextField rateField   = new JTextField("8.5", 12);
    private final JTextField tenureField = new JTextField("24", 12);
    private final JLabel emiLabel      = new JLabel("-");
    private final JLabel interestLabel = new JLabel("-");
    private final JLabel totalLabel    = new JLabel("-");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Month", "EMI", "Interest", "Principal", "Balance"}, 0);

    // Functional: formatting function passed around as a value.
    private static final Function<Double, String> RUPEES = v -> String.format("Rs. %,.2f", v);

    public EmiCalculatorGUI() {
        super("EMI Calculator - Banking Domain");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel input = new JPanel(new GridLayout(4, 2, 8, 8));
        input.setBorder(BorderFactory.createTitledBorder("Loan Details"));
        input.add(new JLabel("Loan Amount (Rs.):"));     input.add(amountField);
        input.add(new JLabel("Interest Rate (% p.a.):")); input.add(rateField);
        input.add(new JLabel("Tenure (months):"));        input.add(tenureField);
        JButton calcBtn = new JButton("Calculate");
        JButton resetBtn = new JButton("Reset");
        input.add(calcBtn); input.add(resetBtn);

        JPanel result = new JPanel(new GridLayout(3, 2, 8, 8));
        result.setBorder(BorderFactory.createTitledBorder("Result"));
        result.add(new JLabel("Monthly EMI:"));    result.add(emiLabel);
        result.add(new JLabel("Total Interest:")); result.add(interestLabel);
        result.add(new JLabel("Total Payment:"));  result.add(totalLabel);
        emiLabel.setFont(emiLabel.getFont().deriveFont(Font.BOLD, 14f));

        JPanel top = new JPanel(new GridLayout(1, 2, 10, 10));
        top.add(input); top.add(result);

        JTable table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Repayment Schedule"));

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Event handlers written as lambdas
        calcBtn.addActionListener(e -> calculate());
        resetBtn.addActionListener(e -> reset());

        setSize(720, 520);
        setLocationRelativeTo(null);
    }

    private void calculate() {
        try {
            Loan loan = new Loan(
                    Double.parseDouble(amountField.getText().trim()),
                    Double.parseDouble(rateField.getText().trim()),
                    Integer.parseInt(tenureField.getText().trim()));

            emiLabel.setText(RUPEES.apply(EmiService.calculateEmi(loan)));
            interestLabel.setText(RUPEES.apply(EmiService.totalInterest(loan)));
            totalLabel.setText(RUPEES.apply(EmiService.totalPayment(loan)));

            tableModel.setRowCount(0);
            EmiService.schedule(loan).forEach(row -> tableModel.addRow(new Object[]{
                    row.month(),
                    String.format("%,.2f", row.emi()),
                    String.format("%,.2f", row.interest()),
                    String.format("%,.2f", row.principalPart()),
                    String.format("%,.2f", row.balance())}));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in all fields.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reset() {
        amountField.setText(""); rateField.setText(""); tenureField.setText("");
        emiLabel.setText("-"); interestLabel.setText("-"); totalLabel.setText("-");
        tableModel.setRowCount(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmiCalculatorGUI().setVisible(true));
    }
}
