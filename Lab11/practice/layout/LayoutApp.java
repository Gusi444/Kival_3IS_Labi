package practice.layout;
import java.awt.*;
import javax.swing.*;
public class LayoutApp {
    public static JPanel content() {
        JPanel outer = new JPanel(new GridLayout(1, 2, 12, 0));
        JPanel settings = new JPanel(new GridBagLayout());
        settings.setBorder(BorderFactory.createTitledBorder("GridBagLayout"));
        GridBagConstraints cell = new GridBagConstraints(); cell.insets = new Insets(7, 7, 7, 7); cell.fill = GridBagConstraints.HORIZONTAL;
        JTextField name = new JTextField(12); JComboBox<String> language = new JComboBox<>(new String[]{"Java", "Kotlin", "Scala"});
        cell.gridx = 0; cell.gridy = 0; settings.add(new JLabel("Имя:"), cell); cell.gridx = 1; settings.add(name, cell);
        cell.gridx = 0; cell.gridy = 1; settings.add(new JLabel("Язык:"), cell); cell.gridx = 1; settings.add(language, cell);
        JButton apply = new JButton("Показать"); cell.gridx = 0; cell.gridy = 2; cell.gridwidth = 2; settings.add(apply, cell);
        JTextArea preview = new JTextArea("Слева — форма с GridBagLayout.\nВнешний контейнер использует GridLayout.\nИзмените размер окна."); preview.setLineWrap(true); preview.setWrapStyleWord(true); preview.setEditable(false);
        apply.addActionListener(e -> preview.setText("Имя: " + name.getText() + "\nВыбран язык: " + language.getSelectedItem()));
        outer.add(settings); outer.add(new JScrollPane(preview)); outer.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return outer;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Два менеджера компоновки"); window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(content()); window.setSize(720, 300); window.setLocationRelativeTo(null); window.setVisible(true);
        });
    }
}
