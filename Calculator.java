import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculator {
    private JFrame frame;
    private JTextField display;
    private JPanel buttonPanel;
    private boolean darkMode = true;
    private StringBuilder currentInput = new StringBuilder();

    public Calculator() {
        frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(350, 500);
        frame.setLayout(new BorderLayout());
        
        display = new JTextField();
        display.setFont(new Font("Arial", Font.BOLD, 30));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(display, BorderLayout.NORTH);
        
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 10, 10));
        
        String[] buttons = {
            "C", "+/-", "%", "/", "7", "8", "9", "*",
            "4", "5", "6", "-", "1", "2", "3", "+",
            "0", "", ".", "="
        };
        
        for (String text : buttons) {
            if (!text.isEmpty()) {
                JButton button = new JButton(text);
                button.setFont(new Font("Arial", Font.BOLD, 20));
                button.setFocusPainted(false);
                button.addActionListener(new ButtonClickListener());
                buttonPanel.add(button);
            } else {
                buttonPanel.add(new JLabel());
            }
        }
        
        frame.add(buttonPanel, BorderLayout.CENTER);
        
        JButton modeSwitch = new JButton("Light/Dark");
        modeSwitch.setFont(new Font("Arial", Font.BOLD, 16));
        modeSwitch.addActionListener(e -> toggleMode());
        frame.add(modeSwitch, BorderLayout.SOUTH);
        
        applyDarkMode();
        frame.setVisible(true);
    }
    
    private void toggleMode() {
        darkMode = !darkMode;
        if (darkMode) {
            applyDarkMode();
        } else {
            applyLightMode();
        }
    }
    
    private void applyDarkMode() {
        frame.getContentPane().setBackground(Color.BLACK);
        display.setBackground(Color.BLACK);
        display.setForeground(Color.WHITE);
        buttonPanel.setBackground(Color.BLACK);
        updateButtonStyles(Color.DARK_GRAY, Color.WHITE);
    }
    
    private void applyLightMode() {
        frame.getContentPane().setBackground(Color.WHITE);
        display.setBackground(Color.WHITE);
        display.setForeground(Color.BLACK);
        buttonPanel.setBackground(Color.WHITE);
        updateButtonStyles(Color.LIGHT_GRAY, Color.BLACK);
    }
    
    private void updateButtonStyles(Color bgColor, Color fgColor) {
        for (Component comp : buttonPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.setBackground(bgColor);
                button.setForeground(fgColor);
            }
        }
    }
    
    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = ((JButton) e.getSource()).getText();
            
            if (command.equals("C")) {
                currentInput.setLength(0);
            } else if (command.equals("=")) {
                try {
                    currentInput = new StringBuilder(Double.toString(eval(currentInput.toString())));
                } catch (Exception ex) {
                    currentInput.setLength(0);
                    currentInput.append("Error");
                }
            } else {
                currentInput.append(command);
            }
            
            display.setText(currentInput.toString());
        }
    }
    
    private double eval(String expression) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                while (true) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                while (true) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }
                return x;
            }
        }.parse();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}
