package models;

import java.io.Serializable;

/**
 * Represents a drink/beverage sold by the business.
 */
public class Drink implements Serializable {

    private static final long serialVersionUID = 1L;

    private int    drinkId;
    private String drinkName;
    private double price;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Drink() {}

    public Drink(int drinkId, String drinkName, double price) {
        this.drinkId   = drinkId;
        this.drinkName = drinkName;
        this.price     = price;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getDrinkId()   { return drinkId; }
    public void   setDrinkId(int drinkId) { this.drinkId = drinkId; }

    public String getDrinkName() { return drinkName; }
    public void   setDrinkName(String drinkName) { this.drinkName = drinkName; }

    public double getPrice()     { return price; }
    public void   setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("Drink{id=%d, name='%s', price=Ksh %.2f}",
                drinkId, drinkName, price);
    }
}
