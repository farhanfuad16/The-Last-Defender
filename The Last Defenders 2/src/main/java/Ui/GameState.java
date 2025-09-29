package Ui;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Random;

public class GameState {
    private static final GameState INSTANCE = new GameState();
    public static GameState get() { return INSTANCE; }

    public static final int BOARD_SIZE = 11;
    public static final int PERIMETER = 4 * (BOARD_SIZE - 1); // 40

    private final ObservableList<Player> players = FXCollections.observableArrayList();
    private final IntegerProperty currentIndex = new SimpleIntegerProperty(0);
    private final IntegerProperty lastRoll = new SimpleIntegerProperty(0);

    private final Random rng = new Random();

    private GameState() {
        // Default 4 players with distinct colors
        players.add(new Player("Alice",   "#ff3b30")); // red
        players.add(new Player("Bob",     "#34c759")); // green
        players.add(new Player("Charlie", "#007aff")); // blue
        players.add(new Player("Diana",   "#ffcc00")); // yellow
    }

    public ObservableList<Player> players() { return players; }
    public int getCurrentIndex() { return currentIndex.get(); }
    public IntegerProperty currentIndexProperty() { return currentIndex; }
    public int getLastRoll() { return lastRoll.get(); }
    public IntegerProperty lastRollProperty() { return lastRoll; }

    public Player current() { return players.get(getCurrentIndex()); }

    public int roll() {
        int r = rng.nextInt(12) + 1; // 1–12 dice roll
        lastRoll.set(r);
        // move current player
        Player p = current();
        int newPos = (p.getPos() + r) % PERIMETER;
        p.setPos(newPos);
        return r;
    }

    public void endTurn() {
        currentIndex.set((getCurrentIndex() + 1) % players.size());
    }

    // --- Customization: reset players with provided names (2-4 supported) ---
    public void resetPlayers(java.util.List<String> playerNames) {
        players.clear();
        String[] colors = new String[]{"#ff3b30", "#34c759", "#007aff", "#ffcc00"};
        int count = Math.max(2, Math.min(4, playerNames.size()));
        for (int i = 0; i < count; i++) {
            String name = playerNames.get(i) == null || playerNames.get(i).isBlank()
                    ? ("Player" + (i + 1))
                    : playerNames.get(i).trim();
            players.add(new Player(name, colors[i % colors.length]));
        }
        currentIndex.set(0);
        lastRoll.set(0);
    }
}
