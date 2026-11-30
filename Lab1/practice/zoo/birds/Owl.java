package practice.zoo.birds;
public final class Owl extends Bird {
    public Owl(String name, int age) { super(name, age); }
    @Override public boolean canFly() { return true; }
    @Override public String food() { return "мелкие грызуны"; }
    @Override public String move() { return "летит бесшумно"; }
}
