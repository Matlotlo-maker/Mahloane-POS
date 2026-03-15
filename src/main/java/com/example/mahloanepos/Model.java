package com.example.mahloanepos;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Model layer for the Mahloane Food Court POS.
 * Holds menu prices, order state, business logic, and receipt saving.
 */
public class Model {

    // ═══════════════════════════════════════════
    // MENU PRICES
    // ═══════════════════════════════════════════

    // Dinner
    public static final double STEAK_PRICE = 120;
    public static final double CHICKEN_PRICE = 90;
    public static final double BURGER_PRICE = 70;

    // Dessert
    public static final double CAKE_PRICE = 50;
    public static final double ICE_CREAM_PRICE = 40;

    // Drinks
    public static final double COKE_PRICE = 20;
    public static final double JUICE_PRICE = 25;

    // ═══════════════════════════════════════════
    // ORDER STATE
    // ═══════════════════════════════════════════

    private final List<String> selectedItems = new ArrayList<>();
    private double total = 0;
    private String dessert = null;
    private double dessertPrice = 0;
    private String drink = null;
    private double drinkPrice = 0;

    // ═══════════════════════════════════════════
    // ITEM MANAGEMENT
    // ═══════════════════════════════════════════

    public void addItem(String name, double price) {
        selectedItems.add(name + " - M" + (int) price);
        total += price;
    }

    public void removeItem(String name, double price) {
        selectedItems.remove(name + " - M" + (int) price);
        total -= price;
    }

    public void setDessert(String name, double price) {
        // Remove previous dessert price
        total -= dessertPrice;
        this.dessert = name;
        this.dessertPrice = price;
        total += price;
    }

    public void clearDessert() {
        total -= dessertPrice;
        dessert = null;
        dessertPrice = 0;
    }

    public void setDrink(String name, double price) {
        // Remove previous drink price
        total -= drinkPrice;
        this.drink = name;
        this.drinkPrice = price;
        total += price;
    }

    // ═══════════════════════════════════════════
    // CALCULATIONS
    // ═══════════════════════════════════════════

    public double getTotal() {
        return total;
    }

    public boolean isEmpty() {
        return selectedItems.isEmpty() && dessert == null && drink == null;
    }

    /**
     * @throws IllegalArgumentException if cash is insufficient
     */
    public double calculateChange(double cashPaid) {
        if (cashPaid < total) {
            throw new IllegalArgumentException(
                    String.format("Cash (M %.2f) is less than the total (M %.2f).", cashPaid, total));
        }
        return cashPaid - total;
    }

    // ═══════════════════════════════════════════
    // RECEIPT
    // ═══════════════════════════════════════════

    public List<String> getAllItems() {
        List<String> all = new ArrayList<>(selectedItems);
        if (dessert != null)
            all.add(dessert + " - M" + (int) dessertPrice);
        if (drink != null)
            all.add(drink + " - M" + (int) drinkPrice);
        return all;
    }

    public void saveReceipt(double cashPaid, double change) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("receipts.txt", true))) {

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = LocalDateTime.now().format(formatter);

            writer.println("══════════════════════════════════════");
            writer.println("       MAHLOANE FOOD COURT");
            writer.println("       Mahloane Food Court POS");
            writer.println("══════════════════════════════════════");
            writer.println("Date: " + timestamp);
            writer.println("──────────────────────────────────────");
            writer.println("ORDER ITEMS:");

            for (String item : getAllItems()) {
                writer.println("  • " + item);
            }

            writer.println("──────────────────────────────────────");
            writer.printf("  TOTAL:       M %.2f%n", total);
            writer.printf("  CASH PAID:   M %.2f%n", cashPaid);
            writer.printf("  CHANGE:      M %.2f%n", change);
            writer.println("══════════════════════════════════════");
            writer.println();

        } catch (IOException e) {
            System.err.println("Error saving receipt: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════
    // RESET
    // ═══════════════════════════════════════════

    public void reset() {
        selectedItems.clear();
        total = 0;
        dessert = null;
        dessertPrice = 0;
        drink = null;
        drinkPrice = 0;
    }
}
