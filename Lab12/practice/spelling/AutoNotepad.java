package practice.spelling;
import practice.editor.Notepad;
import java.util.*;
import java.util.regex.*;
import javax.swing.*;
import javax.swing.event.*;
public class AutoNotepad extends Notepad {
    private static final Map<String, String> FIXES = Map.of("сабака", "собака", "пожалуста", "пожалуйста", "извените", "извините", "агурец", "огурец");
    private static final Pattern WORD = Pattern.compile("\\p{L}+");
    private long version;
    private final javax.swing.Timer timer;
    private SwingWorker<String, Void> pending;
    public AutoNotepad() {
        super(); info.setText("Автозамена после паузы 700 мс: сабака, пожалуста, извените, агурец");
        timer = new javax.swing.Timer(700, e -> inspect()); timer.setRepeats(false);
        document.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { changed(); }
            public void removeUpdate(DocumentEvent e) { changed(); }
            public void changedUpdate(DocumentEvent e) { changed(); }
            private void changed() { version++; timer.restart(); }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { timer.stop(); if (pending != null) pending.cancel(true); }
        });
    }
    public static String corrected(String source) {
        Matcher words = WORD.matcher(source); StringBuilder result = new StringBuilder();
        while (words.find()) {
            String old = words.group(), replacement = FIXES.getOrDefault(old.toLowerCase(Locale.ROOT), old);
            if (old.equals(old.toUpperCase(Locale.ROOT))) replacement = replacement.toUpperCase(Locale.ROOT);
            else if (Character.isUpperCase(old.charAt(0))) replacement = Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1);
            words.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        return words.appendTail(result).toString();
    }
    private void inspect() {
        // Снимок и его версия читаются на EDT, замены ищутся в SwingWorker.
        String source = document.getText(); long expected = version;
        int selectionStart = document.getSelectionStart(), selectionEnd = document.getSelectionEnd();
        if (pending != null) pending.cancel(true);
        pending = new SwingWorker<>() {
            @Override protected String doInBackground() { return corrected(source); }
            @Override protected void done() {
                if (isCancelled() || !isDisplayable() || version != expected) return;
                try {
                    String replacement = get();
                    if (replacement.equals(source)) return;
                    document.setText(replacement);
                    document.select(mappedOffset(source, selectionStart), mappedOffset(source, selectionEnd));
                    timer.stop(); info.setText("Автозамена выполнена");
                } catch (Exception ex) { info.setText("Не удалось проверить текст"); }
            }
        };
        pending.execute();
    }
    public static int mappedOffset(String source, int position) {
        // Позиция переводится по полным словам: не обрезаем слово на границе каретки.
        int delta = 0; Matcher words = WORD.matcher(source);
        while (words.find()) {
            if (words.start() >= position) break;
            String old = words.group(), replacement = corrected(old);
            if (words.end() <= position) delta += replacement.length() - old.length();
            else return words.start() + delta + Math.min(position - words.start(), replacement.length());
        }
        return position + delta;
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new AutoNotepad().setVisible(true)); }
}
