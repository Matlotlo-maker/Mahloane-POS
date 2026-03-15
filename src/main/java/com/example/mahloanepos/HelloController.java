package com.example.mahloanepos;

import com.example.mahloanepos.Model;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class HelloController {

    // ── Dinner ──
    @FXML
    private CheckBox steakBox;
    @FXML
    private CheckBox chickenBox;
    @FXML
    private CheckBox burgerBox;

    // ── Dessert ──
    @FXML
    private RadioButton cakeRadio;
    @FXML
    private RadioButton icecreamRadio;
    @FXML
    private ToggleGroup dessertGroup;

    // ── Payment ──
    @FXML
    private TextField totalField;
    @FXML
    private TextField cashField;
    @FXML
    private TextField changeField;

    // ── Time ──
    @FXML
    private Label timeLabel;

    // ── MODEL ──
    private final Model model = new Model();

    @FXML
    public void initialize() {

        wireCheckBox(steakBox, "Steak", Model.STEAK_PRICE);
        wireCheckBox(chickenBox, "Chicken", Model.CHICKEN_PRICE);
        wireCheckBox(burgerBox, "Burger", Model.BURGER_PRICE);

        // ── Dessert radio listener ──
        dessertGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == cakeRadio)
                model.setDessert("Cake", Model.CAKE_PRICE);
            else if (newVal == icecreamRadio)
                model.setDessert("Ice Cream", Model.ICE_CREAM_PRICE);
            else
                model.clearDessert();
            refreshTotal();
        });

        // ── Start clock ──
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss");
        Timeline clock = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> timeLabel.setText(LocalDateTime.now().format(formatter))));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
        timeLabel.setText(LocalDateTime.now().format(formatter));
    }

    private void wireCheckBox(CheckBox box, String name, double price) {
        box.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected)
                model.addItem(name, price);
            else
                model.removeItem(name, price);
            refreshTotal();
        });
    }

    // ═══════════════════════════════════════════
    // DRINK SELECTION
    // ═══════════════════════════════════════════

    @FXML
    private void selectCoke() {
        model.setDrink("Coke", Model.COKE_PRICE);
        refreshTotal();
    }

    @FXML
    private void selectJuice() {
        model.setDrink("Juice", Model.JUICE_PRICE);
        refreshTotal();
    }

    // ═══════════════════════════════════════════
    // VIEW UPDATES
    // ═══════════════════════════════════════════

    private void refreshTotal() {
        totalField.setText(String.format("M %.2f", model.getTotal()));
    }

    // ═══════════════════════════════════════════
    // ACTIONS
    // ═══════════════════════════════════════════

    @FXML
    private void calculateChange() {
        String cashText = cashField.getText().trim();

        if (cashText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Cash Entered",
                    "Please enter the cash amount paid.");
            return;
        }

        double cash;
        try {
            cash = Double.parseDouble(cashText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input",
                    "Please enter a valid numeric amount.");
            return;
        }

        try {
            double change = model.calculateChange(cash);
            changeField.setText(String.format("M %.2f", change));
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Insufficient Cash", e.getMessage());
        }
    }

    @FXML
    private void saveOrder() {
        if (model.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Empty Order",
                    "Please select at least one item before saving.");
            return;
        }

        String cashText = cashField.getText().trim();
        if (cashText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Cash Entered",
                    "Please enter the cash amount and calculate change first.");
            return;
        }

        double cash;
        try {
            cash = Double.parseDouble(cashText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input",
                    "Please enter a valid numeric amount.");
            return;
        }

        try {
            double change = model.calculateChange(cash);
            model.saveReceipt(cash, change);

            showAlert(Alert.AlertType.INFORMATION, "Order Saved",
                    "Your order has been saved successfully!\nReceipt written to receipts.txt");

            changeField.setText(String.format("M %.2f", change));
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Insufficient Cash", e.getMessage());
        }
    }

    @FXML
    private void resetOrder() {
        model.reset();

        steakBox.setSelected(false);
        chickenBox.setSelected(false);
        burgerBox.setSelected(false);

        dessertGroup.selectToggle(null);

        totalField.setText("");
        cashField.setText("");
        changeField.setText("");
    }

    @FXML
    private void exitSystem() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Confirmation");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Any unsaved orders will be lost.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Stage stage = (Stage) totalField.getScene().getWindow();
            stage.close();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
