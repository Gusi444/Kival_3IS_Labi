package practice.calc;
import java.math.*;
import java.util.regex.Pattern;
public final class Arithmetic {
    private static final String NUMBER = "[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?";
    private static final Pattern FORM = Pattern.compile("\\s*(" + NUMBER + ")\\s*([+*/-])\\s*(" + NUMBER + ")\\s*");
    public static BigDecimal evaluate(String expression) {
        var match = FORM.matcher(expression);
        if (!match.matches()) throw new IllegalArgumentException("Формат: число операция число");
        return apply(new BigDecimal(match.group(1)), match.group(2), new BigDecimal(match.group(3)));
    }
    public static BigDecimal apply(BigDecimal left, String operation, BigDecimal right) {
        return switch (operation) {
            case "+" -> left.add(right);
            case "-" -> left.subtract(right);
            case "*" -> left.multiply(right);
            case "/" -> left.divide(right, MathContext.DECIMAL64);
            default -> throw new IllegalArgumentException("Неизвестная операция");
        };
    }
}
