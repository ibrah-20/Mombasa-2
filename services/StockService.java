package services;

import database.DBConnection;
import models.Stock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * StockService — data-access layer for all stock-related operations.
 *
 * Each branch client uses this service against the SAME central MySQL
 * database.  In a real distributed deployment each branch would hold its
 * own local DB; for this simulation a single DB with branch_name
 * discrimination is used, which still satisfies the assignment goals.
 */
public class StockService {

    private static final Logger LOG = Logger.getLogger(StockService.class.getName());

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns the current stock record for the given drink at the given branch,
     * or {@code null} if no record exists.
     */
    public Stock getStock(String branchName, int drinkId) {
        final String sql =
            "SELECT branch_name, drink_id, quantity, minimum_threshold " +
            "FROM stock WHERE branch_name = ? AND drink_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, branchName);
            ps.setInt(2, drinkId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOG.severe("getStock error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Checks whether {@code branch} has at least {@code requiredQty} units
     * of {@code drinkId} available.
     *
     * @return true if enough stock exists
     */
    public boolean isStockAvailable(String branchName, int drinkId, int requiredQty) {
        Stock s = getStock(branchName, drinkId);
        return s != null && s.getQuantity() >= requiredQty;
    }

    /**
     * Deducts {@code quantity} units from the branch's stock.
     * Uses a conditional UPDATE to guard against race conditions.
     *
     * @return the updated {@link Stock} record, or {@code null} on failure
     */
    public Stock deductStock(String branchName, int drinkId, int quantity) {
        final String sql =
            "UPDATE stock SET quantity = quantity - ? " +
            "WHERE branch_name = ? AND drink_id = ? AND quantity >= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setString(2, branchName);
            ps.setInt(3, drinkId);
            ps.setInt(4, quantity);   // guard: only update if still sufficient

            int rows = ps.executeUpdate();
            if (rows == 1) {
                return getStock(branchName, drinkId);   // return refreshed record
            }
        } catch (SQLException e) {
            LOG.severe("deductStock error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns all stock records that are at or below their minimum threshold
     * for the given branch.
     */
    public List<Stock> getLowStockItems(String branchName) {
        final String sql =
            "SELECT branch_name, drink_id, quantity, minimum_threshold " +
            "FROM stock " +
            "WHERE branch_name = ? AND quantity <= minimum_threshold";

        List<Stock> result = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, branchName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOG.severe("getLowStockItems error: " + e.getMessage());
        }
        return result;
    }

    /**
     * Restocks a branch with the supplied quantity (called by HQ).
     */
    public boolean restock(String branchName, int drinkId, int addQty) {
        final String sql =
            "UPDATE stock SET quantity = quantity + ? " +
            "WHERE branch_name = ? AND drink_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, addQty);
            ps.setString(2, branchName);
            ps.setInt(3, drinkId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            LOG.severe("restock error: " + e.getMessage());
        }
        return false;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private Stock mapRow(ResultSet rs) throws SQLException {
        return new Stock(
            rs.getString("branch_name"),
            rs.getInt("drink_id"),
            rs.getInt("quantity"),
            rs.getInt("minimum_threshold")
        );
    }
}
