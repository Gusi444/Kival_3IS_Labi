package practice.zoo.birds;
import practice.zoo.Animal;
public abstract class Bird extends Animal {
    protected Bird(String name, int age) { super(name, age); }
    public abstract boolean canFly();
}
