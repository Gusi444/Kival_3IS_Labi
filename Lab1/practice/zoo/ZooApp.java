package practice.zoo;
import practice.zoo.birds.*;
import java.util.List;
public class ZooApp {
    public static void main(String[] args) {
        List<Animal> residents = List.of(new Owl("Филин", 4), new Penguin("Пин", 2));
        for (Animal resident : residents)
            System.out.printf("%s (%d): %s; питание — %s%n", resident.nickname(), resident.age(), resident.move(), resident.food());
    }
}
