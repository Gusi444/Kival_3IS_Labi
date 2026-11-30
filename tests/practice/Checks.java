package practice;
import practice.calc.Arithmetic;
import practice.finance.SavingsApp;
import practice.sort.SortApp;
import practice.calendar.YearApp;
import practice.cards.Pack;
import practice.files.LineArchive;
import practice.xml.XmlTreeApp;
import practice.spelling.AutoNotepad;
import java.math.BigDecimal;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.swing.*;
public class Checks {
    private static int passed;
    private static void require(boolean good, String message) { if (!good) throw new AssertionError(message); passed++; }
    private static void near(double actual, double expected) { require(Math.abs(actual - expected) <= Math.max(1, Math.abs(expected)) * 1e-10, actual + " != " + expected); }
    private interface Action { void run() throws Exception; }
    private static void reject(Action operation) throws Exception {
        boolean rejected = false;
        try { operation.run(); } catch (IllegalArgumentException | ArithmeticException | IllegalStateException | NoSuchElementException | java.io.IOException | org.xml.sax.SAXException ex) { rejected = true; }
        require(rejected, "Invalid operation accepted");
    }
    public static void main(String[] args) throws Exception {
        require(Arithmetic.evaluate("0.1+0.2").compareTo(new BigDecimal("0.3")) == 0, "Decimal arithmetic");
        require(Arithmetic.evaluate("2*6.5").intValueExact() == 13, "Multiplication");
        require(Arithmetic.evaluate("-3 - -2").intValueExact() == -1, "Signs");
        require(Arithmetic.evaluate("7/2").compareTo(new BigDecimal("3.5")) == 0, "Division");
        reject(() -> Arithmetic.evaluate("1/0")); reject(() -> Arithmetic.evaluate("2+3+4")); reject(() -> Arithmetic.evaluate("text"));
        near(SavingsApp.future(500, 8, 3), 629.856); near(SavingsApp.requiredRate(500, 629.856, 3), 8);
        near(SavingsApp.future(500, 8, 0), 500); near(SavingsApp.requiredRate(500, 250, 1), -50);
        reject(() -> SavingsApp.future(1, -100, 1)); reject(() -> SavingsApp.requiredRate(1, 2, 0));
        Random random = new Random(728);
        for (int length = 0; length < 80; length++) {
            int[] values = random.ints(length, -100, 101).toArray(), expected = values.clone();
            Arrays.sort(expected); SortApp.bubble(values); require(Arrays.equals(values, expected), "Bubble sort " + length);
        }
        require(YearApp.leap("2400") && YearApp.leap("2028"), "Leap years");
        require(!YearApp.leap("2100") && !YearApp.leap("2025"), "Common years");
        reject(() -> YearApp.leap("abc")); reject(() -> YearApp.leap("-1")); reject(() -> YearApp.leap("999999999999"));
        Pack pack = new Pack(); pack.mix(); List<Pack.Card> hand = new ArrayList<>();
        for (int i = 0; i < 52; i++) pack.deal(hand);
        require(pack.remaining() == 0 && new HashSet<>(hand).size() == 52, "All cards unique");
        reject(() -> pack.deal(hand)); Pack.Card first = hand.get(0); pack.takeBack(first, hand);
        require(pack.remaining() == 1 && hand.size() == 51, "Transfer back"); reject(() -> pack.takeBack(first, hand));
        for (Pack.Card card : new ArrayList<>(hand)) pack.takeBack(card, hand);
        require(pack.remaining() == 52 && hand.isEmpty(), "Complete return");
        Path temporary = Files.createTempDirectory("friend-labs-");
        try {
            List<String> samples = List.of("", "one", "a\na\nb\na\n", "\n\n", "a\r\na\r\n", "a\ra\r", "а😀\nб\nа😀\n", "x\nx", "x".repeat(70000) + "\n");
            for (int i = 0; i < samples.size(); i++) {
                Path source = temporary.resolve("in" + i), encoded = temporary.resolve("archive" + i), output = temporary.resolve("out" + i);
                Files.writeString(source, samples.get(i), StandardCharsets.UTF_8);
                int removed = LineArchive.encode(source, encoded); LineArchive.decode(encoded, output);
                require(Arrays.equals(Files.readAllBytes(source), Files.readAllBytes(output)), "Exact file restoration " + i);
                if (i == 2) require(removed == 2, "Duplicate counter");
            }
            Path bad = temporary.resolve("bad"), output = temporary.resolve("untouched");
            Files.write(bad, new byte[]{1, 2, 3}); Files.writeString(output, "keep");
            reject(() -> LineArchive.decode(bad, output)); require(Files.readString(output).equals("keep"), "Invalid archive overwrote output");
            Path xml = temporary.resolve("tree.xml");
            Files.writeString(xml, "<library><book>Java</book><book><![CDATA[XML]]></book></library>");
            var tree = XmlTreeApp.read(xml); require(tree.toString().equals("library") && tree.getChildCount() == 2, "SAX hierarchy");
            require(tree.getChildAt(1).getChildAt(0).toString().equals("XML"), "CDATA");
            Files.writeString(xml, "<a id=\"1\"/>"); reject(() -> XmlTreeApp.read(xml));
            Files.writeString(xml, "<a><b></a>"); reject(() -> XmlTreeApp.read(xml));
            Files.writeString(xml, "<!DOCTYPE a [<!ENTITY x SYSTEM 'file:///no-file'>]><a>&x;</a>"); reject(() -> XmlTreeApp.read(xml));
        } finally {
            try (var paths = Files.list(temporary)) { for (Path path : paths.toList()) Files.delete(path); }
            Files.delete(temporary);
        }
        require(AutoNotepad.corrected("Сабака, ПОЖАЛУСТА! извените.").equals("Собака, ПОЖАЛУЙСТА! извините."), "Case and punctuation");
        require(AutoNotepad.corrected("сабакан агурец").equals("сабакан огурец"), "Whole words");
        require(AutoNotepad.mappedOffset("пожалуста ", 10) == 11, "Caret after longer replacement");
        require(AutoNotepad.mappedOffset("пожалуста", 4) == 4, "Caret inside word");
        SwingUtilities.invokeAndWait(() -> {
            JPanel calculator = practice.window.CalculatorWindow.panel();
            List<JTextField> inputs = new ArrayList<>(); JButton run = null; JLabel result = null;
            for (var component : calculator.getComponents()) {
                if (component instanceof JTextField field) inputs.add(field);
                if (component instanceof JButton button && button.getText().equals("Вычислить")) run = button;
                if (component instanceof JLabel label && label.getText().contains("Результат")) result = label;
            }
            require(run != null && result != null && inputs.size() == 2, "Calculator controls");
            inputs.get(0).setText("0.1"); inputs.get(1).setText("0.2"); run.doClick();
            require(result.getText().equals("Ответ: 0.3"), "GUI calculation");
            JPanel layout = practice.layout.LayoutApp.content();
            require(layout.getLayout() instanceof java.awt.GridLayout, "Outer GridLayout");
            require(((JPanel) layout.getComponent(0)).getLayout() instanceof java.awt.GridBagLayout, "Inner GridBagLayout");
        });
        System.out.println("OK: " + passed + " checks");
    }
}
