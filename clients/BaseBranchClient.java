package clients;

import models.Customer;
import models.Drink;
import models.Order;
import models.Stock;
import rmi.HQService;
import services.OrderService;
import services.StockService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * BaseBranchClient — shared console UI and business logic for every branch.
 *
 * Each branch subclass simply supplies its own branch name and HQ host.
 * Override {@code getHQHost()} if HQ runs on a different machine.
 */
public abstract class BaseBranchClient {

    private static final Logger LOG = Logger.getLogger(BaseBranchClient.class.getName());

    protected final String       branchName;
    protected final OrderService orderService = new OrderService();
    protected final StockService stockService = new StockService();

    // RMI stub — connected lazily
    private HQService hqService;
    private services.BridgeServer bridge;


    protected BaseBranchClient(String branchName) {
        this.branchName = branchName;
    }

    private void startBridge() {
        try {
            bridge = new services.BridgeServer(branchName);
            bridge.start();
        } catch (Exception e) {
            System.err.println("⚠  Failed to start Antigravity Web Bridge: " + e.getMessage());
        }
    }

    /** Override to point to the actual HQ host in a real network. */
    protected String getHQHost() { return "localhost"; }

    // ── RMI connection ────────────────────────────────────────────────────────

    private HQService getHQ() {
        if (hqService == null) {
            try {
                Registry registry = LocateRegistry.getRegistry(
                    getHQHost(), HQService.RMI_PORT);
                hqService = (HQService) registry.lookup(HQService.SERVICE_NAME);
                System.out.println(ts() + " Connected to HQ server at " + getHQHost());
            } catch (Exception e) {
                System.err.println(ts() + " ⚠  Cannot connect to HQ: " + e.getMessage());
                System.err.println("   Reports and remote recording will be unavailable.");
            }
        }
        return hqService;
    }

    // ── Main menu loop ────────────────────────────────────────────────────────

    public void run() {
        Scanner sc = new Scanner(System.in);
        printBanner();
        HQService conn = getHQ(); // attempt connection at startup
        startBridge();            // launch web interface
        
        if (conn != null && bridge != null) {
            bridge.setHQService(conn);
        }

        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.printf( "║  Branch: %-28s║%n", branchName);
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Place Customer Order             ║");
            System.out.println("║  2. View Stock Levels                ║");
            System.out.println("║  3. Reports (from HQ)                ║");
            System.out.println("║  4. Exit                             ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Select option: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> placeOrder(sc);
                case "2" -> viewStock();
                case "3" -> reportsMenu(sc);
                case "4" -> { running = false; System.out.println("Goodbye!"); }
                default  -> System.out.println("Invalid option. Try again.");
            }
        }
        sc.close();
    }

    // ── Place Order flow ──────────────────────────────────────────────────────

    private void placeOrder(Scanner sc) {
        System.out.println("\n── Customer Details ──────────────────────");

        System.out.print("Customer Name : ");
        String name = sc.nextLine().trim();

        System.out.print("Phone Number  : ");
        String phone = sc.nextLine().trim();

        Customer customer = orderService.getOrCreateCustomer(name, phone);
        if (customer == null) {
            System.out.println("ERROR: Could not register customer. Check DB connection.");
            return;
        }
        System.out.println("Welcome, " + customer.getCustomerName() + "!");

        // Show drink menu
        List<Drink> drinks = orderService.getAllDrinks();
        if (drinks.isEmpty()) {
            System.out.println("No drinks available at the moment.");
            return;
        }
        System.out.println("\n── Available Drinks ──────────────────────");
        for (Drink d : drinks) {
            System.out.printf("  [%d] %-25s Ksh %.2f%n",
                    d.getDrinkId(), d.getDrinkName(), d.getPrice());
        }

        System.out.print("\nEnter Drink ID : ");
        int drinkId;
        try { drinkId = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid drink ID."); return; }

        Drink chosen = orderService.getDrinkById(drinkId);
        if (chosen == null) {
            System.out.println("Drink not found.");
            return;
        }

        System.out.print("Enter Quantity : ");
        int qty;
        try { qty = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid quantity."); return; }

        if (qty <= 0) { System.out.println("Quantity must be at least 1."); return; }

        // Stock check
        System.out.println("\n── Processing Order ──────────────────────");
        if (!stockService.isStockAvailable(branchName, drinkId, qty)) {
            Stock s = stockService.getStock(branchName, drinkId);
            int available = s != null ? s.getQuantity() : 0;
            System.out.println("❌ ORDER REJECTED — Insufficient stock.");
            System.out.println("   Requested: " + qty + " | Available: " + available);
            return;
        }

        // Deduct stock
        Stock updatedStock = stockService.deductStock(branchName, drinkId, qty);
        if (updatedStock == null) {
            System.out.println("ERROR: Stock deduction failed. Please retry.");
            return;
        }

        // Save order locally
        double total = chosen.getPrice() * qty;
        Order order = new Order(customer.getCustomerId(), drinkId, qty, branchName, total);
        Order saved = orderService.saveOrder(order);

        if (saved == null) {
            System.out.println("ERROR: Order could not be saved.");
            return;
        }

        System.out.println("✔  ORDER PLACED SUCCESSFULLY!");
        System.out.println("   Order ID   : #" + saved.getOrderId());
        System.out.println("   Customer   : " + customer.getCustomerName());
        System.out.println("   Drink      : " + chosen.getDrinkName());
        System.out.println("   Quantity   : " + qty);
        System.out.println("   Total      : Ksh " + String.format("%.2f", total));
        System.out.println("   Branch     : " + branchName);
        System.out.println("   Date       : " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // Send to HQ
        sendOrderToHQ(saved);

        // Low-stock check after deduction
        if (updatedStock.isBelowThreshold()) {
            System.out.println("\n⚠  LOW STOCK detected for DrinkID=" + drinkId
                    + " | Remaining=" + updatedStock.getQuantity()
                    + " | Threshold=" + updatedStock.getMinimumThreshold());
            sendLowStockAlert(updatedStock);
        }
    }

    // ── View Stock ────────────────────────────────────────────────────────────

    private void viewStock() {
        System.out.println("\n── Stock Levels at " + branchName + " ────────────────");

        List<Drink> drinks = orderService.getAllDrinks();
        System.out.printf("  %-5s %-25s %-10s %-10s %-8s%n",
                "ID", "Drink", "In Stock", "Threshold", "Status");
        System.out.println("  " + "─".repeat(60));

        for (Drink d : drinks) {
            Stock s = stockService.getStock(branchName, d.getDrinkId());
            if (s != null) {
                System.out.printf("  %-5d %-25s %-10d %-10d %-8s%n",
                        d.getDrinkId(), d.getDrinkName(),
                        s.getQuantity(), s.getMinimumThreshold(),
                        s.isBelowThreshold() ? "⚠ LOW" : "OK");
            }
        }
    }

    // ── Reports menu ──────────────────────────────────────────────────────────

    private void reportsMenu(Scanner sc) {
        HQService hq = getHQ();
        if (hq == null) {
            System.out.println("Cannot reach HQ for reports.");
            return;
        }

        System.out.println("\n── Reports ───────────────────────────────");
        System.out.println("  1. Customer Orders");
        System.out.println("  2. Orders Per Branch");
        System.out.println("  3. Revenue Per Branch");
        System.out.println("  4. Grand Total Revenue");
        System.out.println("  5. Low Stock Alert Report");
        System.out.println("  6. Back");
        System.out.print("Select: ");

        try {
            switch (sc.nextLine().trim()) {
                case "1" -> System.out.println(hq.getCustomerOrdersReport());
                case "2" -> System.out.println(hq.getOrdersPerBranchReport());
                case "3" -> System.out.println(hq.getRevenuePerBranchReport());
                case "4" -> System.out.println(hq.getTotalRevenueReport());
                case "5" -> System.out.println(hq.getLowStockAlertReport());
                case "6" -> { /* back */ }
                default  -> System.out.println("Invalid option.");
            }
        } catch (Exception e) {
            System.out.println("Error fetching report: " + e.getMessage());
        }
    }

    // ── HQ communication helpers ──────────────────────────────────────────────

    private void sendOrderToHQ(Order order) {
        HQService hq = getHQ();
        if (hq == null) return;
        try {
            String response = hq.recordOrder(order);
            System.out.println(ts() + " [HQ] " + response);
        } catch (Exception e) {
            LOG.warning("Failed to send order to HQ: " + e.getMessage());
        }
    }

    private void sendLowStockAlert(Stock stock) {
        HQService hq = getHQ();
        if (hq == null) return;
        try {
            String response = hq.sendLowStockAlert(stock);
            System.out.println(ts() + " [HQ ALERT RESPONSE] " + response);
        } catch (Exception e) {
            LOG.warning("Failed to send low-stock alert to HQ: " + e.getMessage());
        }
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private String ts() {
        return "[" + LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("HH:mm:ss")) + "]";
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.printf( "║   DRINK DISTRIBUTION SYSTEM — %-26s║%n", branchName + " BRANCH");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
