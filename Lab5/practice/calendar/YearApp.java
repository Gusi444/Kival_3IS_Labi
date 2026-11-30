package practice.calendar;
import java.io.*;
public class YearApp {
    public static boolean leap(String input) {
        int year = Integer.parseInt(input.trim());
        if (year < 1) throw new IllegalArgumentException("Допустим положительный год");
        if (year % 400 == 0) return true;
        if (year % 100 == 0) return false;
        return year % 4 == 0;
    }
    public static void main(String[] args) throws IOException {
        System.out.print("Год: ");
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        try {
            if (line == null) throw new IllegalArgumentException("Нет входных данных");
            System.out.println(leap(line) ? "В этом году 366 дней" : "В этом году 365 дней");
        } catch (NumberFormatException ex) { System.out.println("Нужен целый год в диапазоне int"); }
        catch (IllegalArgumentException ex) { System.out.println(ex.getMessage()); }
    }
}
