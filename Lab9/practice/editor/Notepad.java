package practice.editor;
import java.awt.*;
import java.awt.event.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.event.*;
public class Notepad extends JFrame {
    protected final JTextArea document = new JTextArea(22, 70);
    protected final JLabel info = new JLabel("Новый документ — UTF-8");
    private final JFileChooser dialog = new JFileChooser();
    private Path opened;
    private boolean modified;
    public Notepad() {
        setTitle("Блокнот"); setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        document.setLineWrap(true); document.setWrapStyleWord(true); document.setFont(new Font(Font.SERIF, Font.PLAIN, 18));
        add(new JScrollPane(document)); add(info, BorderLayout.SOUTH);
        JMenuBar bar = new JMenuBar(); JMenu file = new JMenu("Документ"), edit = new JMenu("Правка");
        bar.add(file); bar.add(edit); setJMenuBar(bar);
        addItem(file, "Новый", KeyEvent.VK_N, () -> { if (mayDiscard()) { document.setText(""); opened = null; modified = false; updateTitle(); } });
        addItem(file, "Открыть…", KeyEvent.VK_O, this::load);
        addItem(file, "Сохранить", KeyEvent.VK_S, () -> save(false));
        JMenuItem saveAs = new JMenuItem("Сохранить как…"); saveAs.addActionListener(e -> save(true)); file.add(saveAs);
        JMenuItem exit = new JMenuItem("Закрыть"); exit.addActionListener(e -> closeDocument()); file.add(exit);
        addItem(edit, "Выделить всё", KeyEvent.VK_A, document::selectAll);
        document.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { change(); }
            public void removeUpdate(DocumentEvent e) { change(); }
            public void changedUpdate(DocumentEvent e) { change(); }
            private void change() { modified = true; updateTitle(); }
        });
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) { closeDocument(); } });
        pack(); setLocationRelativeTo(null);
    }
    private void addItem(JMenu menu, String title, int key, Runnable action) {
        JMenuItem item = new JMenuItem(title); item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(e -> action.run()); menu.add(item);
    }
    private void updateTitle() { setTitle((modified ? "* " : "") + (opened == null ? "Без имени" : opened.getFileName()) + " — Блокнот"); }
    private boolean mayDiscard() {
        if (!modified) return true;
        int choice = JOptionPane.showConfirmDialog(this, "Сохранить текущий текст?", "Документ изменён", JOptionPane.YES_NO_CANCEL_OPTION);
        if (choice == JOptionPane.YES_OPTION) return save(false);
        return choice == JOptionPane.NO_OPTION;
    }
    private void load() {
        if (!mayDiscard() || dialog.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path path = dialog.getSelectedFile().toPath();
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            document.setText(text); document.setCaretPosition(0); opened = path; modified = false; updateTitle(); info.setText("Загружен " + path);
        } catch (IOException ex) { showError(ex); }
    }
    private boolean save(boolean anotherName) {
        Path path = opened;
        if (anotherName || path == null) {
            if (dialog.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
            path = dialog.getSelectedFile().toPath();
            if (Files.exists(path) && JOptionPane.showConfirmDialog(this, "Заменить существующий файл?", "Сохранение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
        }
        try {
            Files.writeString(path, document.getText(), StandardCharsets.UTF_8); opened = path; modified = false;
            updateTitle(); info.setText("Сохранён " + path); return true;
        } catch (IOException ex) { showError(ex); return false; }
    }
    private void showError(IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Операция не выполнена", JOptionPane.ERROR_MESSAGE); }
    protected void closeDocument() { if (mayDiscard()) dispose(); }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new Notepad().setVisible(true)); }
}
