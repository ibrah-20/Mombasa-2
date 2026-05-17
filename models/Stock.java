package models;

import java.io.Serializable;

/**
 * Represents the stock level of a particular drink at a branch.
 */
public class Stock implements Serializable {

    private static final long serialVersionUID = 1L;

    private String branchName;
    private int    drinkId;
    private int    quantity;
    private int    minimumThreshold;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Stock() {}

    public Stock(String branchName, int drinkId, int quantity, int minimumThreshold) {
        this.branchName       = branchName;
        this.drinkId          = drinkId;
        this.quantity         = quantity;
        this.minimumThreshold = minimumThreshold;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public String getBranchName()       { return branchName; }
    public void   setBranchName(String branchName) { this.branchName = branchName; }

    public int    getDrinkId()          { return drinkId; }
    public void   setDrinkId(int drinkId) { this.drinkId = drinkId; }

    public int    getQuantity()         { return quantity; }
    public void   setQuantity(int quantity) { this.quantity = quantity; }

    public int    getMinimumThreshold() { return minimumThreshold; }
    public void   setMinimumThreshold(int minimumThreshold) {
        this.minimumThreshold = minimumThreshold;
    }

    /** Returns true when the current quantity is at or below the threshold. */
    public boolean isBelowThreshold() {
        return quantity <= minimumThreshold;
    }

    @Override
    public String toString() {
        return String.format(
                "Stock{branch='%s', drinkId=%d, qty=%d, threshold=%d, lowStock=%b}",
                branchName, drinkId, quantity, minimumThreshold, isBelowThreshold());
    }
}
