package Ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TileEventManager {
    
    public static void handleTileEvent(Player player, Tile tile) {
        switch (tile.getType()) {
            case START:
                handleStartTile(player);
                break;
            case FREE:
                handleFreeTile(player);
                break;
            case CHECKPOST:
                handleCheckpostTile(player);
                break;
            case QUARANTINE:
                handleQuarantineTile(player);
                break;
            case SAFEHAVEN:
                handleSafeHavenTile(player, tile);
                break;
            case TERRITORY:
                handleTerritoryTile(player, tile);
                break;
            case ZOMBIE:
                handleZombieTile(player);
                break;
            case RESOURCE:
                handleResourceTile(player, tile);
                break;
            case SCENARIO:
                handleScenarioTile(player, tile);
                break;
            case SPECIAL:
                handleSpecialTile(player, tile);
                break;
        }
    }
    
    private static void handleStartTile(Player player) {
        if (!player.isInQuarantine()) {
            player.addMoney(200);
            player.addMedicine(2);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Start Tile");
            alert.setHeaderText("Welcome to the Start!");
            alert.setContentText("You received 200 money and 2 medicine!");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Start Tile");
            alert.setHeaderText("You're in quarantine!");
            alert.setContentText("No rewards while in quarantine.");
            alert.showAndWait();
        }
    }
    
    private static void handleFreeTile(Player player) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Free Zone");
        alert.setHeaderText("A peaceful area.");
        alert.setContentText("You can rest safely here. No events occur.");
        alert.showAndWait();
    }
    
    private static void handleCheckpostTile(Player player) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Check-post");
        alert.setHeaderText("You got caught in a check-post!");
        alert.setContentText("The officer threatens you to send to the quarantine zone.\n\n" +
                           "Choose your action:");
        
        ButtonType quarantineButton = new ButtonType("Go to Quarantine");
        ButtonType bribeButton = new ButtonType("Pay Bribe (150 money + 1 medicine)");
        
        alert.getButtonTypes().setAll(quarantineButton, bribeButton);
        
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent()) {
            if (result.get() == quarantineButton) {
                player.setInQuarantine(true);
                Alert quarantineAlert = new Alert(Alert.AlertType.WARNING);
                quarantineAlert.setTitle("Quarantine");
                quarantineAlert.setHeaderText("You've been sent to quarantine!");
                quarantineAlert.setContentText("You'll miss the next round.");
                quarantineAlert.showAndWait();
            } else if (result.get() == bribeButton) {
                if (player.getMoney() >= 150 && player.getMedicine() >= 1) {
                    player.spendMoney(150);
                    player.addMedicine(-1);
                    Alert bribeAlert = new Alert(Alert.AlertType.INFORMATION);
                    bribeAlert.setTitle("Bribe Paid");
                    bribeAlert.setHeaderText("You paid the bribe!");
                    bribeAlert.setContentText("You can continue playing.");
                    bribeAlert.showAndWait();
                } else {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Insufficient Resources");
                    errorAlert.setHeaderText("You don't have enough money or medicine!");
                    errorAlert.setContentText("You'll be sent to quarantine instead.");
                    errorAlert.showAndWait();
                    player.setInQuarantine(true);
                }
            }
        }
    }
    
    private static void handleQuarantineTile(Player player) {
        if (player.isInQuarantine()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Quarantine Zone");
            alert.setHeaderText("You're serving your quarantine sentence.");
            alert.setContentText("The conditions are dire here. You'll be released next turn.");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Quarantine Zone");
            alert.setHeaderText("You've landed in the quarantine zone.");
            alert.setContentText("The conditions are dire here, but you're free to leave.");
            alert.showAndWait();
        }
    }
    
    private static void handleSafeHavenTile(Player player, Tile tile) {
        if (tile.isOwned() && tile.getOwner() != player) {
            // Player lands on owned Safe Haven
            int tradePercentage = tile.getTradePercentage();
            int medicineReward = tile.getMedicineReward();
            int attackReward = tile.getAttackReward();
            
            player.addMedicine(medicineReward);
            player.increaseAttack(attackReward);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Safe Haven");
            alert.setHeaderText("Welcome to " + tile.getOwner().getName() + "'s Safe Haven!");
            alert.setContentText("You received " + medicineReward + " medicine and " + attackReward + " attack!");
            alert.showAndWait();
        } else if (tile.isOwned() && tile.getOwner() == player) {
            // Player lands on their own Safe Haven
            handleOwnedSafeHaven(player, tile);
        } else {
            // Safe Haven is not owned - show trade options
            showSafeHavenTrade(player, tile);
        }
    }
    
    private static void handleOwnedSafeHaven(Player player, Tile tile) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Your Safe Haven");
        alert.setHeaderText("Welcome to your Safe Haven!");
        alert.setContentText("What would you like to do?");
        
        ButtonType upgradeButton = new ButtonType("Upgrade");
        ButtonType setPricesButton = new ButtonType("Set Prices");
        ButtonType justRestButton = new ButtonType("Just Rest");
        
        alert.getButtonTypes().setAll(upgradeButton, setPricesButton, justRestButton);
        
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent()) {
            if (result.get() == upgradeButton) {
                upgradeSafeHaven(player, tile);
            } else if (result.get() == setPricesButton && tile.canSetPrices()) {
                setSafeHavenPrices(tile);
            }
        }
    }
    
    private static void showSafeHavenTrade(Player player, Tile tile) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Safe Haven");
        alert.setHeaderText("Welcome to a Safe Haven! Fancy any Items?");
        alert.setContentText("This is a trading outpost where you can buy supplies and equipment.");
        
        ButtonType tradeButton = new ButtonType("Trade");
        ButtonType buyTileButton = new ButtonType("Buy This Safe Haven");
        ButtonType leaveButton = new ButtonType("Leave");
        
        alert.getButtonTypes().setAll(tradeButton, buyTileButton, leaveButton);
        
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent()) {
            if (result.get() == tradeButton) {
                showTradeOptions(player);
            } else if (result.get() == buyTileButton) {
                buySafeHaven(player, tile);
            }
        }
    }
    
    private static void showTradeOptions(Player player) {
        List<String> options = new ArrayList<>();
        options.add("Buy Medicine (50 money each)");
        options.add("Buy Attack Boost (100 money for +10 attack)");
        options.add("Buy Armor (200 money for +20 health)");
        options.add("Cancel");
        
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Cancel", options);
        dialog.setTitle("Safe Haven Trade");
        dialog.setHeaderText("Choose what to buy:");
        
        Optional<String> result = dialog.showAndWait();
        
        if (result.isPresent()) {
            String choice = result.get();
            if (choice.contains("Medicine")) {
                buyMedicine(player);
            } else if (choice.contains("Attack")) {
                buyAttackBoost(player);
            } else if (choice.contains("Armor")) {
                buyArmor(player);
            }
        }
    }
    
    private static void buyMedicine(Player player) {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Buy Medicine");
        dialog.setHeaderText("How many medicine do you want to buy?");
        dialog.setContentText("Each medicine costs 50 money:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int amount = Integer.parseInt(result.get());
                int cost = amount * 50;
                if (player.getMoney() >= cost) {
                    player.spendMoney(cost);
                    player.addMedicine(amount);
                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Purchase Successful");
                    success.setContentText("You bought " + amount + " medicine for " + cost + " money!");
                    success.showAndWait();
                } else {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Insufficient Money");
                    error.setContentText("You don't have enough money!");
                    error.showAndWait();
                }
            } catch (NumberFormatException e) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Invalid Input");
                error.setContentText("Please enter a valid number!");
                error.showAndWait();
            }
        }
    }
    
    private static void buyAttackBoost(Player player) {
        if (player.getMoney() >= 100) {
            player.spendMoney(100);
            player.increaseAttack(10);
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Purchase Successful");
            success.setContentText("You bought an attack boost for 100 money!");
            success.showAndWait();
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Insufficient Money");
            error.setContentText("You don't have enough money!");
            error.showAndWait();
        }
    }
    
    private static void buyArmor(Player player) {
        if (player.getMoney() >= 200) {
            player.spendMoney(200);
            player.increaseMaxHealth(20);
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Purchase Successful");
            success.setContentText("You bought armor for 200 money! Your max health increased by 20!");
            success.showAndWait();
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Insufficient Money");
            error.setContentText("You don't have enough money!");
            error.showAndWait();
        }
    }
    
    private static void buySafeHaven(Player player, Tile tile) {
        int cost = 1000; // Base cost
        int influenceRequired = 10;
        
        if (player.getMoney() >= cost && player.getInfluence() >= influenceRequired) {
            player.spendMoney(cost);
            tile.setOwner(player);
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Safe Haven Purchased");
            success.setContentText("You now own this Safe Haven! You'll receive benefits when other players trade here.");
            success.showAndWait();
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Requirements Not Met");
            error.setContentText("You need " + cost + " money and " + influenceRequired + " influence to buy this Safe Haven!");
            error.showAndWait();
        }
    }
    
    private static void upgradeSafeHaven(Player player, Tile tile) {
        int upgradeCost = 500 * (tile.getUpgradeLevel() + 1);
        
        if (player.getMoney() >= upgradeCost) {
            player.spendMoney(upgradeCost);
            tile.setUpgradeLevel(tile.getUpgradeLevel() + 1);
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Safe Haven Upgraded");
            success.setContentText("Your Safe Haven has been upgraded! Trade percentage: " + tile.getTradePercentage() + 
                                 "%, Medicine reward: " + tile.getMedicineReward() + ", Attack reward: " + tile.getAttackReward());
            success.showAndWait();
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Insufficient Money");
            error.setContentText("You need " + upgradeCost + " money to upgrade!");
            error.showAndWait();
        }
    }
    
    private static void setSafeHavenPrices(Tile tile) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Set Prices");
        alert.setHeaderText("Price Setting Feature");
        alert.setContentText("This feature will be available in future updates!");
        alert.showAndWait();
    }
    
    private static void handleTerritoryTile(Player player, Tile tile) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Territory");
        alert.setHeaderText("You've entered a territory.");
        alert.setContentText("This area seems safe for now.");
        alert.showAndWait();
    }
    
    private static void handleZombieTile(Player player) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Zombie Attack!");
        alert.setHeaderText("You've encountered zombies!");
        alert.setContentText("Your attack power: " + player.getAttack() + "\nRoll for survival...");
        alert.showAndWait();
        
        // Simple zombie attack logic
        int damage = 50; // Base zombie damage
        if (player.getAttack() > 150) {
            damage = 20; // Reduced damage for high attack
        } else if (player.getAttack() > 100) {
            damage = 35; // Moderate damage
        }
        
        player.takeDamage(damage);
        
        Alert result = new Alert(Alert.AlertType.INFORMATION);
        result.setTitle("Zombie Attack Result");
        result.setHeaderText("You took " + damage + " damage!");
        result.setContentText("Your health: " + player.getHealth() + "/" + player.getMaxHealth());
        result.showAndWait();
    }
    
    private static void handleResourceTile(Player player, Tile tile) {
        int moneyReward = 100;
        int medicineReward = 1;
        
        player.addMoney(moneyReward);
        player.addMedicine(medicineReward);
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resource Found");
        alert.setHeaderText("You found valuable resources!");
        alert.setContentText("You received " + moneyReward + " money and " + medicineReward + " medicine!");
        alert.showAndWait();
    }
    
    private static void handleScenarioTile(Player player, Tile tile) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Scenario Event");
        alert.setHeaderText("A scenario unfolds...");
        alert.setContentText("You must make a choice that will affect your journey.");
        alert.showAndWait();
        
        // Random scenario outcome
        int outcome = (int) (Math.random() * 3);
        switch (outcome) {
            case 0:
                player.addMoney(50);
                Alert good = new Alert(Alert.AlertType.INFORMATION);
                good.setTitle("Good Outcome");
                good.setContentText("You made a good choice! +50 money");
                good.showAndWait();
                break;
            case 1:
                player.takeDamage(25);
                Alert bad = new Alert(Alert.AlertType.WARNING);
                bad.setTitle("Bad Outcome");
                bad.setContentText("Your choice had consequences! -25 health");
                bad.showAndWait();
                break;
            case 2:
                player.increaseAttack(5);
                Alert neutral = new Alert(Alert.AlertType.INFORMATION);
                neutral.setTitle("Neutral Outcome");
                neutral.setContentText("You gained experience! +5 attack");
                neutral.showAndWait();
                break;
        }
    }
    
    private static void handleSpecialTile(Player player, Tile tile) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Special Event");
        alert.setHeaderText("Something special happens!");
        alert.setContentText("You've triggered a special event.");
        alert.showAndWait();
        
        // Special event rewards
        player.addMoney(200);
        player.addMedicine(2);
        player.increaseAttack(10);
        player.increaseInfluence(5);
        
        Alert reward = new Alert(Alert.AlertType.INFORMATION);
        reward.setTitle("Special Rewards");
        reward.setContentText("You received: 200 money, 2 medicine, +10 attack, +5 influence!");
        reward.showAndWait();
    }
}
