package models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a customer order for a beverage at a specific branch.
 */
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    private int           orderId;
    private int           customerId;
    private int           drinkId;
    private int           quantity;
    private String        branch;
    private double        totalPrice;
    private LocalDateTime orderDate;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Order() {
        this.orderDate = LocalDateTime.now();
    }

    public Order(int customerId, int drinkId, int quantity,
                 String branch, double totalPrice) {
        this.customerId = customerId;
        this.drinkId    = drinkId;
        this.quantity   = quantity;
        this.branch     = branch;
        this.totalPrice = totalPrice;
        this.orderDate  = LocalDateTime.now();
    }

    public Order(int orderId, int customerId, int drinkId, int quantity,
                 String branch, double totalPrice, LocalDateTime orderDate) {
        this.orderId    = orderId;
        this.customerId = customerId;
        this.drinkId    = drinkId;
        this.quantity   = quantity;
        this.branch     = branch;
        this.totalPrice = totalPrice;
        this.orderDate  = orderDate;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getOrderId()    { return orderId; }
    public void   setOrderId(int orderId) { this.orderId = orderId; }

    public int    getCustomerId() { return customerId; }
    public void   setCustomerId(int customerId) { this.customerId = customerId; }

    public int    getDrinkId()    { return drinkId; }
    public void   setDrinkId(int drinkId) { this.drinkId = drinkId; }

    public int    getQuantity()   { return quantity; }
    public void   setQuantity(int quantity) { this.quantity = quantity; }

    public String getBranch()     { return branch; }
    public void   setBranch(String branch) { this.branch = branch; }

    public double getTotalPrice() { return totalPrice; }
    public void   setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void          setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format(
                "Order{id=%d, customerId=%d, drinkId=%d, qty=%d, branch='%s', total=Ksh %.2f, date=%s}",
                orderId, customerId, drinkId, quantity, branch, totalPrice,
                orderDate != null ? orderDate.format(fmt) : "N/A");
    }
}
