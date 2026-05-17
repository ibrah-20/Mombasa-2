package models;

import java.io.Serializable;

/**
 * Represents a customer of the beverage business.
 * Implements Serializable so it can be transmitted over RMI.
 */
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    private int    customerId;
    private String customerName;
    private String phone;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Customer() {}

    public Customer(int customerId, String customerName, String phone) {
        this.customerId   = customerId;
        this.customerName = customerName;
        this.phone        = phone;
    }

    /** Constructor used when inserting a new customer (id assigned by DB). */
    public Customer(String customerName, String phone) {
        this.customerName = customerName;
        this.phone        = phone;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getCustomerId()   { return customerId; }
    public void   setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void   setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone()        { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("Customer{id=%d, name='%s', phone='%s'}",
                customerId, customerName, phone);
    }
}
