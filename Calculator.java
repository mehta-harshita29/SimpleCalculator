
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Calculator extends JFrame implements java.awt.event.ActionListener {

    private JTextField display;
    private JLabel history;

    private double firstNumber = 0;
    private String operator = "";
    private boolean newNumber = true;

    private final Color BG = new Color(20, 20, 20);
    private final Color NUMBER = new Color(55, 55, 55);
    private final Color FUNCTION = new Color(165, 165, 165);
    private final Color OPERATOR = new Color(255, 159, 10);

    public Calculator() {

        setTitle("Simple Calculator");
        setSize(370, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(8, 8));

        // Display section
        JPanel displayPanel = new JPanel(new BorderLayout(5, 15));
        displayPanel.setBackground(BG);
        displayPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 15, 15)
        );

        history = new JLabel(" ");
        history.setForeground(Color.LIGHT_GRAY);
        history.setFont(new Font("Arial", Font.PLAIN, 18));
        history.setHorizontalAlignment(SwingConstants.RIGHT);

        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.PLAIN, 34));
        display.setForeground(Color.WHITE);
        display.setBackground(BG);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBorder(null);

        displayPanel.add(history, BorderLayout.NORTH);
        displayPanel.add(display, BorderLayout.CENTER);

        add(displayPanel, BorderLayout.NORTH);

        // Button section
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        buttonPanel.setBackground(BG);
        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 20, 15)
        );

        String[] buttons = {
            "AC", "+/-", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "⌫", "0", ".", "="
        };

        for (String value : buttons) {

            JButton btn = new JButton(value);

            btn.setFont(new Font("Arial", Font.BOLD, 25));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setForeground(Color.WHITE);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (value.equals("AC") ||
                value.equals("+/-") ||
                value.equals("%") ||
                value.equals("⌫")) {

                btn.setBackground(FUNCTION);
                btn.setForeground(Color.BLACK);

            } else if (value.equals("÷") ||
                       value.equals("×") ||
                       value.equals("−") ||
                       value.equals("+") ||
                       value.equals("=")) {

                btn.setBackground(OPERATOR);

            } else {

                btn.setBackground(NUMBER);
            }

            btn.addActionListener(this);
            buttonPanel.add(btn);
        }

        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(java.awt.event.ActionEvent e) {

        String input = e.getActionCommand();

        try {

            // Number input
            if (input.matches("[0-9]")) {

                if (newNumber) {
                    display.setText(input);
                    newNumber = false;
                } else if (display.getText().equals("0")) {
                    display.setText(input);
                } else {
                    display.setText(display.getText() + input);
                }
            }

            // Decimal point
            else if (input.equals(".")) {

                if (newNumber) {
                    display.setText("0.");
                    newNumber = false;
                } else if (!display.getText().contains(".")) {
                    display.setText(display.getText() + ".");
                }
            }

            // Clear
            else if (input.equals("AC")) {

                display.setText("0");
                history.setText(" ");
                firstNumber = 0;
                operator = "";
                newNumber = true;
            }

            // Backspace
            else if (input.equals("⌫")) {

                if (!newNumber) {

                    String value = display.getText();

                    if (value.length() > 1) {
                        display.setText(
                            value.substring(0, value.length() - 1)
                        );
                    } else {
                        display.setText("0");
                        newNumber = true;
                    }
                }
            }

            // Positive / Negative
            else if (input.equals("+/-")) {

                double value =
                    Double.parseDouble(display.getText());

                display.setText(format(-value));
                newNumber = false;
            }

            // Percentage
            else if (input.equals("%")) {

                double value =
                    Double.parseDouble(display.getText());

                display.setText(format(value / 100));
                newNumber = false;
            }

            // Equals
            else if (input.equals("=")) {

                if (!operator.isEmpty() && !newNumber) {
                    calculate();
                    operator = "";
                    newNumber = true;
                }
            }

            // Arithmetic operators
            else {

                if (!operator.isEmpty() && !newNumber) {
                    calculate();
                }

                firstNumber =
                    Double.parseDouble(display.getText());

                operator = input;

                history.setText(
                    format(firstNumber) + " " + operator
                );

                newNumber = true;
            }

        } catch (ArithmeticException ex) {

            display.setText("Error");
            history.setText("Cannot divide by zero");
            operator = "";
            newNumber = true;

        } catch (Exception ex) {

            display.setText("Error");
            history.setText("Invalid calculation");
            operator = "";
            newNumber = true;
        }
    }

    // Calculation method
    private void calculate() {

        double secondNumber =
            Double.parseDouble(display.getText());

        double result;

        String expression =
            format(firstNumber) + " " +
            operator + " " +
            format(secondNumber) + " =";

        switch (operator) {

            case "+":
                result = firstNumber + secondNumber;
                break;

            case "−":
                result = firstNumber - secondNumber;
                break;

            case "×":
                result = firstNumber * secondNumber;
                break;

            case "÷":

                if (secondNumber == 0) {
                    throw new ArithmeticException();
                }

                result = firstNumber / secondNumber;
                break;

            default:
                return;
        }

        if (!Double.isFinite(result)) {
            throw new ArithmeticException();
        }

        history.setText(expression);
        display.setText(format(result));

        firstNumber = result;
    }

    // Number formatting
    private String format(double value) {

        if (!Double.isFinite(value)) {
            return "Error";
        }

        BigDecimal result = BigDecimal.valueOf(value)
            .setScale(8, RoundingMode.HALF_UP)
            .stripTrailingZeros();

        return result.toPlainString();
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Calculator();
        });
    }
}
