package practice.files;
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
public class LineArchive {
    private static final int MAGIC = 0x4c413032;
    private static void different(Path from, Path to) throws IOException {
        if (from.toAbsolutePath().normalize().equals(to.toAbsolutePath().normalize()) || Files.exists(to) && Files.isSameFile(from, to))
            throw new IOException("Результат должен записываться в другой файл");
    }
    public static int encode(Path from, Path to) throws IOException {
        different(from, to);
        String text = Files.readString(from, StandardCharsets.UTF_8);
        List<String> rows = new ArrayList<>();
        var matcher = Pattern.compile("[^\\r\\n]*(?:\\r\\n|\\r|\\n)|[^\\r\\n]+$").matcher(text);
        while (matcher.find()) rows.add(matcher.group());
        Map<String, Integer> numbers = new HashMap<>(); List<String> dictionary = new ArrayList<>();
        int[] order = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            String row = rows.get(i);
            if (!numbers.containsKey(row)) { numbers.put(row, dictionary.size()); dictionary.add(row); }
            order[i] = numbers.get(row);
        }
        int removed = rows.size() - dictionary.size();
        try (var output = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(to)))) {
            output.writeInt(MAGIC); output.writeInt(rows.size()); output.writeInt(dictionary.size()); output.writeInt(removed);
            for (String row : dictionary) {
                byte[] bytes = row.getBytes(StandardCharsets.UTF_8); output.writeInt(bytes.length); output.write(bytes);
            }
            for (int reference : order) output.writeInt(reference);
        }
        return removed;
    }
    public static int decode(Path from, Path to) throws IOException {
        different(from, to);
        byte[] restored;
        try (var input = new DataInputStream(new ByteArrayInputStream(Files.readAllBytes(from)))) {
            if (input.readInt() != MAGIC) throw new IOException("Неизвестный формат");
            int total = input.readInt(), count = input.readInt(), removed = input.readInt();
            if (total < 0 || count < 0 || count > total || removed != total - count || count > input.available() / 4)
                throw new IOException("Поврежден заголовок");
            List<byte[]> dictionary = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                int length = input.readInt();
                if (length <= 0 || length > input.available()) throw new IOException("Повреждена строка");
                dictionary.add(input.readNBytes(length));
            }
            if ((long) total * 4 != input.available()) throw new IOException("Поврежден список индексов");
            var result = new ByteArrayOutputStream(); Set<Integer> used = new HashSet<>();
            for (int i = 0; i < total; i++) {
                int reference = input.readInt();
                if (reference < 0 || reference >= count) throw new IOException("Неверный индекс");
                result.write(dictionary.get(reference)); used.add(reference);
            }
            if (used.size() != count) throw new IOException("Неиспользуемые строки словаря");
            restored = result.toByteArray();
        }
        Files.write(to, restored); return restored.length;
    }
    public static void main(String[] args) {
        if (args.length != 3 || !(args[0].equals("encode") || args[0].equals("decode"))) {
            System.out.println("encode|decode входной_файл выходной_файл"); return;
        }
        try {
            if (args[0].equals("encode")) System.out.println("Удалено повторов: " + encode(Path.of(args[1]), Path.of(args[2])));
            else System.out.println("Восстановлено байтов: " + decode(Path.of(args[1]), Path.of(args[2])));
        } catch (IOException | RuntimeException ex) { System.out.println("Ошибка файла: " + ex.getMessage()); }
    }
}
