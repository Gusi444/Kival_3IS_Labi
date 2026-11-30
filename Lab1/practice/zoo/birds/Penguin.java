package practice.zoo.birds;
public final class Penguin extends Bird {
    public Penguin(String name, int age) { super(name, age); }
    @Override public boolean canFly() { return false; }
    @Override public String food() { return "рыба"; }
    @Override public String move() { return "плывет"; }
}
