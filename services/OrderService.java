package services;

import database.DBConnection;
import models.Customer;
import models.Drink;
import models.Order;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * OrderService — data-access layer for order, drink, and customer operations.
 */
public class OrderService {

    private static final Logger LOG = Logger.getLogger(OrderService.class.getName());

    // ── Drink helpers ─────────────────────────────────────────────────────────

    /** Returns all drinks available in the catalogue. */
    public List<Drink> getAllDrinks() {
        List<Drink> drinks = new ArrayList<>();
        final String sql = "SELECT drink_id, drink_name, price FROM drinks ORDER BY drink_id";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                drinks.add(new Drink(
                    rs.getInt("drink_id"),
                    rs.getString("drink_name"),
                    rs.getDouble("price")));
            }
        } catch (SQLException e) {
            LOG.severe("getAllDrinks error: " + e.getMessage());
        }
        return drinks;
    }

    /** Finds a drink by its ID. Returns {@code null} if not found. */
    public Drink getDrinkById(int drinkId) {
        final String sql = "SELECT drink_id, drink_name, price FROM drinks WHERE drink_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, drinkId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Drink(
                        rs.getInt("drink_id"),
                        rs.getString("drink_name"),
                        rs.getDouble("price"));
                }
            }
        } catch (SQLException e) {
            LOG.severe("getDrinkById error: " + e.getMessage());
        }
        return null;
    }

    // ── Customer helpers ──────────────────────────────────────────────────────

    /**
     * Looks up a customer by phone number.
     * If the customer does not exist, creates a new record and returns it.
     */
    public Customer getOrCreateCustomer(String name, String phone) {
        Customer c = findCustomerByPhone(phone);
        if (c != null){
            if (!c.getCustomerName().equalsIgnoreCase(name)){
                updateCustomerName(c.getCustomerId(), name);
                c.setCustomerName(name);
            }
            return c;
        }

        final String sql =
            "INSERT INTO customers (customer_name, phone) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Customer(keys.getInt(1), name, phone);
                }
            }
        } catch (SQLException e) {
            LOG.severe("getOrCreateCustomer error: " + e.getMessage());
        }
        return null;
    }

     private void updateCustomerName(int customerId, String newName){
            final String sql = "UPDATE customers SET customer_name = ? WHERE customer_id = ?";
            try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setString(1, newName);
                    ps.setInt(2, customerId);
                    ps.executeUpdate();
                } catch (SQLException e){
                    LOG.severe("updateCustomerName error: " + e.getMessage());
                }
        }

    private Customer findCustomerByPhone(String phone) {
        final String sql =
            "SELECT customer_id, customer_name, phone FROM customers WHERE phone = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"));
                }
            }
        } catch (SQLException e) {
            LOG.severe("findCustomerByPhone error: " + e.getMessage());
        }
        return null;
    }

    // ── Order persistence ─────────────────────────────────────────────────────

    /**
     * Persists an order to the database.
     * Sets the generated orderId on the supplied object and returns it.
     */
    public Order saveOrder(Order order) {
        final String sql =
            "INSERT INTO orders (customer_id, drink_id, quantity, branch, total_price, order_date) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomerId());
            ps.setInt(2, order.getDrinkId());
            ps.setInt(3, order.getQuantity());
            ps.setString(4, order.getBranch());
            ps.setDouble(5, order.getTotalPrice());
            ps.setTimestamp(6, Timestamp.valueOf(
                order.getOrderDate() != null ? order.getOrderDate() : LocalDateTime.now()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setOrderId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            LOG.severe("saveOrder error: " + e.getMessage());
            return null;
        }
        return order;
    }

    // ── Alert persistence ─────────────────────────────────────────────────────

    /**
     * Records a low-stock alert in the stock_alerts table.
     */
    public void saveStockAlert(String branchName, int drinkId, int qty, int threshold) {
        final String sql =
            "INSERT INTO stock_alerts (branch_name, drink_id, quantity, threshold) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, branchName);
            ps.setInt(2, drinkId);
            ps.setInt(3, qty);
            ps.setInt(4, threshold);
            ps.executeUpdate();

        } catch (SQLException e) {
            LOG.severe("saveStockAlert error: " + e.getMessage());
        }
    }
}
