package practice.zoo;
public abstract class Animal implements Movable {
    private final String nickname;
    private final int age;
    protected Animal(String nickname, int age) {
        if (nickname == null || nickname.isBlank() || age < 0) throw new IllegalArgumentException("Проверьте имя и возраст");
        this.nickname = nickname; this.age = age;
    }
    public String nickname() { return nickname; }
    public int age() { return age; }
    public abstract String food();
}
