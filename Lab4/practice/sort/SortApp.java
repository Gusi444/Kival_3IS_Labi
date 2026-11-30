package practice.sort;
import java.util.*;
public class SortApp {
    public static void bubble(int[] data) {
        // Проход справа налево: минимальный элемент перемещается к началу.
        int start = 0;
        while (start < data.length - 1) {
            boolean changed = false;
            for (int index = data.length - 1; index > start; index--) {
                if (data[index] < data[index - 1]) {
                    int value = data[index]; data[index] = data[index - 1]; data[index - 1] = value;
                    changed = true;
                }
            }
            if (!changed) return;
            start++;
        }
    }
    public static void main(String[] args) {
        try {
            int[] values = Arrays.stream(args).mapToInt(Integer::parseInt).toArray();
            System.out.println("До: " + Arrays.toString(values)); bubble(values);
            System.out.println("После: " + Arrays.toString(values));
        } catch (NumberFormatException ex) { System.out.println("Аргументы должны быть целыми числами"); }
    }
}
