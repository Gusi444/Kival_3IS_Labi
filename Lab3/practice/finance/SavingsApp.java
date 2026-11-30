package practice.finance;
public class SavingsApp {
    private static void validate(double capital, int steps) {
        if (!Double.isFinite(capital) || capital <= 0 || steps < 0) throw new IllegalArgumentException("Капитал > 0, периоды >= 0");
    }
    public static double future(double capital, double percent, int steps) {
        validate(capital, steps);
        if (!Double.isFinite(percent) || percent <= -100) throw new IllegalArgumentException("Процент должен быть больше -100");
        double total = capital;
        // Пошаговое начисление процентов вместо возведения в степень.
        for (int step = 0; step < steps; step++) {
            total += total * (percent / 100);
            if (!Double.isFinite(total)) throw new IllegalArgumentException("Переполнение суммы");
        }
        return total;
    }
    public static double requiredRate(double capital, double goal, int steps) {
        validate(capital, steps); validate(goal, steps);
        if (steps == 0) throw new IllegalArgumentException("Для поиска ставки число периодов > 0");
        double rate = 100 * Math.expm1((Math.log(goal) - Math.log(capital)) / steps);
        if (!Double.isFinite(rate)) throw new IllegalArgumentException("Ставка вне диапазона");
        return rate;
    }
    public static void main(String[] args) {
        if (args.length != 4 || !(args[0].equals("sum") || args[0].equals("rate"))) {
            System.out.println("sum капитал процент периоды\nrate капитал цель периоды"); return;
        }
        try {
            double a = Double.parseDouble(args[1]), b = Double.parseDouble(args[2]);
            int n = Integer.parseInt(args[3]);
            System.out.printf(java.util.Locale.US, "%.8f%n", args[0].equals("sum") ? future(a, b, n) : requiredRate(a, b, n));
        } catch (IllegalArgumentException ex) { System.out.println("Ошибка: " + ex.getMessage()); }
    }
}
