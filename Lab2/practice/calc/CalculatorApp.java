package practice.calc;
import java.io.*;
public class CalculatorApp {
    public static void main(String[] args) throws IOException {
        var input = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Калькулятор. Пустая строка — выход. Пример: 2 * 6.5");
        String line;
        while ((line = input.readLine()) != null && !line.isBlank()) {
            try { System.out.println(Arithmetic.evaluate(line).stripTrailingZeros().toPlainString()); }
            catch (IllegalArgumentException | ArithmeticException ex) { System.out.println("Ошибка вычисления: " + ex.getMessage()); }
        }
    }
}
