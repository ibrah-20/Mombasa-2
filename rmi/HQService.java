package rmi;

import models.Order;
import models.Stock;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * HQService — the RMI remote interface exposed by the Headquarters server.
 *
 * Each branch client calls these methods over the network to:
 *   • Record completed orders
 *   • Send low-stock alerts
 *   • Request report generation
 */
public interface HQService extends Remote {
    int    RMI_PORT     = 1099;
    String SERVICE_NAME = "HQService";


    /**
     * Called by a branch after successfully processing an order.
     * HQ stores the order in the central database.
     *
     * @param order the completed order
     * @return confirmation message
     */
    String recordOrder(Order order) throws RemoteException;

    /**
     * Called by a branch when stock for a drink falls at or below the threshold.
     *
     * @param stock the current stock record that triggered the alert
     * @return confirmation message
     */
    String sendLowStockAlert(Stock stock) throws RemoteException;

    /**
     * Prints the "Customers who made orders" report to the HQ console.
     */
    String getCustomerOrdersReport() throws RemoteException;

    /**
     * Prints orders grouped by branch.
     */
    String getOrdersPerBranchReport() throws RemoteException;

    /**
     * Prints total revenue per branch.
     */
    String getRevenuePerBranchReport() throws RemoteException;

    /**
     * Prints the grand total revenue across all branches.
     */
    String getTotalRevenueReport() throws RemoteException;

    /**
     * Prints the low-stock alert report.
     */
    String getLowStockAlertReport() throws RemoteException;
}
