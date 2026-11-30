package practice.cards;
import java.util.*;
public final class Pack {
    public record Card(int rank, String suit) {
        public Card {
            if (rank < 2 || rank > 14 || !List.of("♠", "♥", "♦", "♣").contains(suit)) throw new IllegalArgumentException("Некорректная карта");
        }
        @Override public String toString() {
            return (rank <= 10 ? Integer.toString(rank) : switch (rank) { case 11 -> "J"; case 12 -> "Q"; case 13 -> "K"; default -> "A"; }) + suit;
        }
    }
    private final Deque<Card> queue = new ArrayDeque<>();
    private final Set<Card> present = new HashSet<>();
    public Pack() {
        for (String suit : List.of("♠", "♥", "♦", "♣")) for (int rank = 2; rank <= 14; rank++) {
            Card card = new Card(rank, suit); queue.addLast(card); present.add(card);
        }
    }
    public int remaining() { return queue.size(); }
    public void mix() {
        List<Card> temporary = new ArrayList<>(queue); Collections.shuffle(temporary);
        queue.clear(); queue.addAll(temporary);
    }
    public Card deal(List<Card> recipient) {
        Objects.requireNonNull(recipient);
        Card card = queue.getFirst();
        if (!recipient.add(card)) throw new IllegalArgumentException("Получатель не принял карту");
        queue.removeFirst(); present.remove(card); return card;
    }
    public void takeBack(Card card, List<Card> holder) {
        Objects.requireNonNull(card); Objects.requireNonNull(holder);
        if (present.contains(card)) throw new IllegalStateException("Такая карта уже в колоде");
        if (!holder.remove(card)) throw new IllegalArgumentException("У игрока нет этой карты");
        queue.addLast(card); present.add(card);
    }
    public static void main(String[] args) {
        Pack pack = new Pack(); pack.mix(); List<Card> player = new ArrayList<>();
        for (int count = 0; count < 6; count++) pack.deal(player);
        System.out.println("Игрок: " + player + "; осталось: " + pack.remaining());
        Card returned = player.get(0); pack.takeBack(returned, player);
        try { pack.takeBack(returned, player); }
        catch (IllegalStateException ex) { System.out.println(ex.getMessage()); }
        System.out.println("После возврата: " + pack.remaining());
    }
}
