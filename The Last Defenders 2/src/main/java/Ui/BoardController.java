package Ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.concurrent.Task;
import javafx.concurrent.Service;
import javafx.application.Platform;

import java.io.IOException;
import java.util.*;

public class BoardController {

    @FXML private GridPane boardGrid;
    @FXML private Button btnBackToLobby, btnRollDice;

    @FXML private Label p1Name, p1Stats, p1Pos;
    @FXML private Label p2Name, p2Stats, p2Pos;
    @FXML private Label p3Name, p3Stats, p3Pos;
    @FXML private Label p4Name, p4Stats, p4Pos;
    @FXML private Label turnLabel, lastRollLabel, timerLabel;

    private final Map<Player, Circle> tokens = new HashMap<>();
    private Timer turnTimer;
    private int timeRemaining = 60; // 1 minute
    private boolean hasRolled = false;

    private static final int N = 11;
    private static final int PERIM = 40;
    private static final int TURN_TIME_SECONDS = 60;

    @FXML
    public void initialize() {
        // Build board
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(65, 65);
                cell.setStyle("-fx-border-color: black; -fx-background-color: #1b1b1b;");
                if (isEdge(r, c)) {
                    String label = tileLabelFor(r, c);
                    Button tile = new Button(label);
                    tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    tile.setStyle("-fx-background-color: " + tileColorFor(r, c) +
                            "; -fx-border-color: black; -fx-font-size: 10;");
                    // Default behavior without custom image for zombie tiles
                    tile.setOnAction(e -> showTileInfo(tile.getText()));
                    cell.getChildren().add(tile);
                }
                boardGrid.add(cell, c, r);
            }
        }

        // Tokens for players
        for (Player p : GameState.get().players()) {
            Circle token = new Circle(10);
            token.setFill(Paint.valueOf(p.getColor()));
            tokens.put(p, token);
            placeToken(p, p.getPos());
        }

        updatePlayerPanels();
        updateHeader();
        startTurnTimer();

        btnRollDice.setOnAction(e -> {
            if (!hasRolled) {
                int roll = GameState.get().roll();
                lastRollLabel.setText("Last Roll: " + roll);
                placeToken(GameState.get().current(), GameState.get().current().getPos());
                updatePlayerPanels();
                hasRolled = true;
                btnRollDice.setDisable(true);
                
                // Trigger tile event for the current position
                Player currentPlayer = GameState.get().current();
                int position = currentPlayer.getPos();
                int[] rc = indexToRC(position);
                String tileType = tileLabelFor(rc[0], rc[1]);
                showTileInfo(tileType);
                
                // Auto-advance to next player after a short delay
                Timer autoAdvanceTimer = new Timer();
                autoAdvanceTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        Platform.runLater(() -> {
                            advanceToNextPlayer();
                        });
                    }
                }, 3000); // 3 second delay after rolling to allow for tile events
            }
        });

        btnBackToLobby.setOnAction(e -> goBackToLobby());
    }

    

    private void updatePlayerPanels() {
        var players = GameState.get().players();
        if (players.size() > 0) updatePanel(players.get(0), p1Name, p1Stats, p1Pos); else clearPanel(p1Name, p1Stats, p1Pos);
        if (players.size() > 1) updatePanel(players.get(1), p2Name, p2Stats, p2Pos); else clearPanel(p2Name, p2Stats, p2Pos);
        if (players.size() > 2) updatePanel(players.get(2), p3Name, p3Stats, p3Pos); else clearPanel(p3Name, p3Stats, p3Pos);
        if (players.size() > 3) updatePanel(players.get(3), p4Name, p4Stats, p4Pos); else clearPanel(p4Name, p4Stats, p4Pos);
    }

    private void updatePanel(Player p, Label name, Label stats, Label pos) {
        name.setText(p.getName());
        stats.setText(p.getHealth() + "/" + p.getMaxHealth() + " HP | $" + p.getMoney() + 
                " | ATK " + p.getAttack() + " | INF " + p.getInfluence() + " | Med " + p.getMedicine());
        pos.setText("Pos: " + p.getPos() + " / " + PERIM);
    }

    private void clearPanel(Label name, Label stats, Label pos) {
        name.setText("-");
        stats.setText("");
        pos.setText("");
    }

    private void updateHeader() {
        Player current = GameState.get().current();
        turnLabel.setText("Turn: " + current.getName());
        lastRollLabel.setText("Last Roll: " + GameState.get().getLastRoll());
        updatePlayerPanels();
    }

    private boolean isEdge(int r, int c) {
        return r == 0 || c == 0 || r == N - 1 || c == N - 1;
    }

    private String tileLabelFor(int r, int c) {
        int position = getPositionFromRC(r, c);
        
        // Define specific tiles at certain positions
        if (position == 0) return "Start";
        if (position == 10) return "Check-post";
        if (position == 20) return "Quarantine";
        if (position == 30) return "Free";
        
        // Random tiles for other positions - Safe Haven replaces Free tiles
        TileType[] types = {TileType.SAFEHAVEN, TileType.TERRITORY, TileType.ZOMBIE, 
                           TileType.RESOURCE, TileType.SCENARIO, TileType.SPECIAL};
        int idx = position % types.length;
        return types[idx].getDisplayName();
    }

    private String tileColorFor(int r, int c) {
        String label = tileLabelFor(r, c);
        for (TileType type : TileType.values()) {
            if (type.getDisplayName().equals(label)) {
                return type.getColor();
            }
        }
        return "lightgray";
    }
    
    private int getPositionFromRC(int r, int c) {
        int side = N - 1;
        if (r == 0) return c;
        else if (c == N - 1) return side + r;
        else if (r == N - 1) return side * 2 + (side - c);
        else return side * 3 + (side - r);
    }

    private void showTileInfo(String type) {
        Player currentPlayer = GameState.get().current();
        int position = currentPlayer.getPos();
        
        // Create tile object based on type and position
        TileType tileType = getTileTypeFromName(type);
        Tile tile = new Tile(tileType, type, position);
        
        // Handle tile event
        TileEventManager.handleTileEvent(currentPlayer, tile);
        
        // Update player panels after tile event
        updatePlayerPanels();
    }
    
    private TileType getTileTypeFromName(String name) {
        for (TileType type : TileType.values()) {
            if (type.getDisplayName().equals(name)) {
                return type;
            }
        }
        return TileType.FREE; // Default fallback
    }

    private void placeToken(Player p, int pos) {
        Circle tk = tokens.get(p);
        if (tk.getParent() != null) {
            ((Pane) tk.getParent()).getChildren().remove(tk);
        }
        int[] rc = indexToRC(pos);
        Node cell = getNodeByRowColumnIndex(rc[0], rc[1], boardGrid);
        if (cell instanceof StackPane sp) {
            int idx = GameState.get().players().indexOf(p);
            StackPane.setAlignment(tk, Pos.BOTTOM_CENTER);
            tk.setTranslateX((idx - 1.5) * 14);
            tk.setTranslateY(-6);
            sp.getChildren().add(tk);
        }
    }

    private int[] indexToRC(int index) {
        int side = N - 1;
        if (index < side) return new int[]{0, index};
        else if (index < side * 2) return new int[]{index - side, N - 1};
        else if (index < side * 3) return new int[]{N - 1, (N - 1) - (index - side * 2)};
        else return new int[]{(N - 1) - (index - side * 3), 0};
    }

    private Node getNodeByRowColumnIndex(int row, int col, GridPane gridPane) {
        for (Node node : gridPane.getChildren()) {
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if ((r == null ? 0 : r) == row && (c == null ? 0 : c) == col) return node;
        }
        return null;
    }

    private void goBackToLobby() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Ui/Lobby.fxml"));
            Stage stage = (Stage) btnBackToLobby.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 900, 600));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startTurnTimer() {
        if (turnTimer != null) {
            turnTimer.cancel();
        }
        
        timeRemaining = TURN_TIME_SECONDS;
        hasRolled = false;
        btnRollDice.setDisable(false);
        updateTimerDisplay();
        
        turnTimer = new Timer();
        turnTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    timeRemaining--;
                    updateTimerDisplay();
                    
                    if (timeRemaining <= 0) {
                        // Time's up - advance to next player
                        advanceToNextPlayer();
                    }
                });
            }
        }, 1000, 1000); // Start after 1 second, repeat every 1 second
    }

    private void updateTimerDisplay() {
        int minutes = timeRemaining / 60;
        int seconds = timeRemaining % 60;
        timerLabel.setText(String.format("Time: %d:%02d", minutes, seconds));
        
        // Change color based on time remaining
        if (timeRemaining <= 10) {
            timerLabel.setStyle("-fx-text-fill: red; -fx-font-size: 16; -fx-font-weight: bold;");
        } else if (timeRemaining <= 30) {
            timerLabel.setStyle("-fx-text-fill: orange; -fx-font-size: 16; -fx-font-weight: bold;");
        } else {
            timerLabel.setStyle("-fx-text-fill: green; -fx-font-size: 16; -fx-font-weight: bold;");
        }
    }

    private void advanceToNextPlayer() {
        if (turnTimer != null) {
            turnTimer.cancel();
        }
        
        GameState.get().endTurn();
        updateHeader();
        startTurnTimer();
    }
}
