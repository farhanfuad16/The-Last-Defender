package Ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LobbyController {



    // Menus
    @FXML private VBox mainMenu;
    @FXML private VBox startSubMenu;
    @FXML private VBox aiSubMenu;
    @FXML private VBox playerSelectMenu;
    @FXML private VBox coopSubMenu;
    @FXML private VBox settingsMenu;

    // Main menu buttons
    @FXML private Button btnStart;
    @FXML private Button btnLoad;
    @FXML private Button btnSettings;
    @FXML private Button btnExit;

    // Start submenu
    @FXML private Button btnAI;
    @FXML private Button btnCoop;
    @FXML private Button btnPrevious1;

    // AI submenu
    @FXML private Button btnSelectPlayer;
    @FXML private Button btnPrevious2;

    //select player sub menu
    @FXML private Button btn2Players;
    @FXML private Button btn3Players;
    @FXML private Button btn4Players;
    @FXML private Button btnBackFromPlayerSelect;



    // Co-op submenu
    @FXML private Button btnCreateRoom;
    @FXML private Button btnSearchRoom;
    @FXML private Button btnPrevious3;

    // Settings
    @FXML private CheckBox chkSound;
    @FXML private TextField txtPlayerName;
    @FXML private Button btnSaveSettings;
    @FXML private Button btnPrevious4;

    // Data
    private String playerName = "Player1";
    private boolean soundEnabled = true;
    private int money = 1000;
    private int exp = 0;

    @FXML
    private void initialize() {
        // start menu music if enabled
        AudioManager.get().setEnabled(chkSound.isSelected());
        AudioManager.get().playMenuLoop();
        // --- Main menu actions ---
        btnStart.setOnAction(e -> switchMenu(mainMenu, startSubMenu));
        btnLoad.setOnAction(e -> loadPreviousGame());
        btnSettings.setOnAction(e -> switchMenu(mainMenu, settingsMenu));
        btnExit.setOnAction(e -> exitGame());

        // --- Start submenu ---
        btnAI.setOnAction(e -> switchMenu(startSubMenu, aiSubMenu));
        btnCoop.setOnAction(e -> switchMenu(startSubMenu, coopSubMenu));
        btnPrevious1.setOnAction(e -> switchMenu(startSubMenu, mainMenu));

        // --- AI submenu ---
        btnSelectPlayer.setOnAction(event -> switchMenu(aiSubMenu,playerSelectMenu));
        btnBackFromPlayerSelect.setOnAction(e -> switchMenu(playerSelectMenu,aiSubMenu));
        btnPrevious2.setOnAction(e -> switchMenu(aiSubMenu, startSubMenu));

        // Player count selection -> ask for names then start
        btn2Players.setOnAction(e -> promptNamesAndStart(2));
        btn3Players.setOnAction(e -> promptNamesAndStart(3));
        btn4Players.setOnAction(e -> promptNamesAndStart(4));

        // --- Co-op submenu ---
        btnCreateRoom.setOnAction(e -> {
            System.out.println("Creating new room...");
            promptPlayerCountThenNames();
        });
        btnSearchRoom.setOnAction(e -> {
            System.out.println("Searching room... enter ID...");
            promptPlayerCountThenNames();
        });
        btnPrevious3.setOnAction(e -> switchMenu(coopSubMenu, startSubMenu));

        // --- Settings submenu ---
        btnSaveSettings.setOnAction(e -> {
            playerName = txtPlayerName.getText().isEmpty() ? playerName : txtPlayerName.getText();
            soundEnabled = chkSound.isSelected();
            AudioManager.get().setEnabled(soundEnabled);
            if (soundEnabled) AudioManager.get().playMenuLoop(); else AudioManager.get().stopAll();
            System.out.println("Settings saved: " + playerName + " | Sound: " + soundEnabled);
            switchMenu(settingsMenu, mainMenu);
        });
        btnPrevious4.setOnAction(e -> switchMenu(settingsMenu, mainMenu));
    }

    // --- Helper method to switch menus ---
    private void switchMenu(VBox from, VBox to) {
        from.setVisible(false);
        from.setManaged(false);
        to.setVisible(true);
        to.setManaged(true);
    }

    // --- Load previous save ---
    private void loadPreviousGame() {
        System.out.println("Loading saved game...");
        System.out.println("Player: " + playerName + " | Money: " + money + " | EXP: " + exp);
        loadBoard();
    }

    // --- Load board.fxml ---
    private void loadBoard() {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/Ui/Board.fxml")));
            Stage stage = (Stage) mainMenu.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 900));
            stage.show();
            System.out.println("Board.fxml loaded for player " + playerName);
            if (AudioManager.get().isEnabled()) AudioManager.get().playBoardLoop();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Board.fxml");
        }
    }

    // --- Prompt for names and initialize GameState ---
    private void promptNamesAndStart(int count) {
        String defaultBase = System.getProperty("user.name", "Player");
        TextInputDialog[] dialogs = new TextInputDialog[count];
        String[] names = new String[count];
        for (int i = 0; i < count; i++) {
            TextInputDialog d = new TextInputDialog(i == 0 ? playerName : defaultBase + (i + 1));
            d.setHeaderText(null);
            d.setTitle("Player Names");
            d.setContentText("Enter name for Player " + (i + 1) + ":");
            dialogs[i] = d;
        }

        for (int i = 0; i < count; i++) {
            var result = dialogs[i].showAndWait();
            names[i] = result.isPresent() && !result.get().isBlank() ? result.get().trim() : ("Player" + (i + 1));
        }

        java.util.List<String> list = java.util.Arrays.asList(names);
        GameState.get().resetPlayers(list);
        loadBoard();
    }

    // --- Co-op: choose player count then names ---
    private void promptPlayerCountThenNames() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("2 Players", "2 Players", "3 Players", "4 Players");
        dialog.setHeaderText(null);
        dialog.setTitle("Co-op Setup");
        dialog.setContentText("How many players?");
        var res = dialog.showAndWait();
        if (res.isEmpty()) return;
        int count = res.get().startsWith("4") ? 4 : (res.get().startsWith("3") ? 3 : 2);
        promptNamesAndStart(count);
    }

    // --- Exit game ---
    private void exitGame() {
        Stage stage = (Stage) btnExit.getScene().getWindow();
        stage.close();
    }
}
