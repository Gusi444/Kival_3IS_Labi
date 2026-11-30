package practice.window;
import practice.calc.Arithmetic;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;
public class CalculatorWindow {
    public static JPanel panel() {
        JPanel content = new JPanel(new GridBagLayout());
        JTextField left = new JTextField(12), right = new JTextField(12);
        JComboBox<String> operation = new JComboBox<>(new String[]{"+", "-", "*", "/"});
        JLabel result = new JLabel("Результат появится здесь");
        JButton calculate = new JButton("Вычислить"), clear = new JButton("Сбросить");
        GridBagConstraints cell = new GridBagConstraints(); cell.insets = new Insets(8, 8, 8, 8);
        cell.gridy = 0; content.add(new JLabel("Первое число"), cell); content.add(new JLabel("Действие"), cell); content.add(new JLabel("Второе число"), cell);
        cell.gridy = 1; content.add(left, cell); content.add(operation, cell); content.add(right, cell);
        cell.gridy = 2; content.add(calculate, cell); content.add(clear, cell);
        cell.gridy = 3; cell.gridwidth = 3; content.add(result, cell);
        Runnable compute = () -> {
            try {
                BigDecimal value = Arithmetic.apply(new BigDecimal(left.getText().trim()), (String) operation.getSelectedItem(), new BigDecimal(right.getText().trim()));
                result.setText("Ответ: " + value.stripTrailingZeros().toPlainString());
            } catch (IllegalArgumentException | ArithmeticException ex) { result.setText("Ошибка: проверьте числа и деление на ноль"); }
        };
        calculate.addActionListener(e -> compute.run()); left.addActionListener(e -> compute.run()); right.addActionListener(e -> compute.run());
        clear.addActionListener(e -> { left.setText(""); right.setText(""); result.setText("Результат появится здесь"); left.requestFocusInWindow(); });
        return content;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Арифметика"); window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.add(panel()); window.pack(); window.setMinimumSize(new Dimension(550, 240)); window.setLocationRelativeTo(null); window.setVisible(true);
        });
    }
}
