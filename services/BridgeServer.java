package services;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import models.Customer;
import models.Drink;
import models.Order;
import models.Stock;
import rmi.HQService;


import java.io.*;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BridgeServer — provides a JSON API for the Antigravity Frontend.
 * 
 * This allows the HTML/JS frontend to communicate with the Java Services
 * (OrderService, StockService) directly.
 */
public class BridgeServer {

    private final String branchName;
    private final OrderService orderService = new OrderService();
    private final StockService stockService = new StockService();
    private HQService hqService;
    private final int port = 8080;

    public BridgeServer(String branchName) {
        this.branchName = branchName;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // --- Serve Static HTML ---
        server.createContext("/", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    File file = new File("mombasa.html");
                    byte[] bytes = Files.readAllBytes(file.toPath());
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } catch (IOException e) {
                    String msg = "500 Internal Server Error";
                    exchange.sendResponseHeaders(500, msg.length());
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(msg.getBytes());
                    }
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });

        // --- Inventory API ---
        server.createContext("/api/inventory", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<Drink> drinks = orderService.getAllDrinks();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < drinks.size(); i++) {
                    Drink d = drinks.get(i);
                    Stock s = stockService.getStock(branchName, d.getDrinkId());
                    int qty = s != null ? s.getQuantity() : 0;
                    int threshold = s != null ? s.getMinimumThreshold() : 10;
                    
                    json.append(String.format(
                        "{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"qty\":%d,\"threshold\":%d}",
                        d.getDrinkId(), d.getDrinkName(), d.getPrice(), qty, threshold
                    ));
                    if (i < drinks.size() - 1) json.append(",");
                }
                json.append("]");
                sendResponse(exchange, 200, json.toString());
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });

        // --- Order API ---
        server.createContext("/api/order", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))
                        .lines().collect(Collectors.joining("\n"));
                
                // Simple manual JSON parsing (assuming { "name": "...", "phone": "...", "drinkId": X, "qty": Y })
                try {
                    String name = getValue(body, "name");
                    String phone = getValue(body, "phone");
                    int drinkId = Integer.parseInt(getValue(body, "drinkId"));
                    int qty = Integer.parseInt(getValue(body, "qty"));
                    
                    Customer cust = orderService.getOrCreateCustomer(name, phone);
                    Drink drink = orderService.getDrinkById(drinkId);
                    
                    if (cust != null && drink != null && stockService.isStockAvailable(branchName, drinkId, qty)) {
                        stockService.deductStock(branchName, drinkId, qty);
                        Order order = new Order(cust.getCustomerId(), drinkId, qty, branchName, drink.getPrice() * qty);
                        Order saved = orderService.saveOrder(order);
                        
                        // Sync to HQ if connected
                        if (hqService != null) {
                            try {
                                String hqResp = hqService.recordOrder(saved);
                                System.out.println("[BRIDGE] ☁  HQ SYNC: " + hqResp);
                            } catch (Exception e) {
                                System.err.println("[BRIDGE] ⚠  HQ SYNC FAILED: " + e.getMessage());
                            }
                        }
                        
                        // Terminal Reflection
                        System.out.println("\n[ANTIGRAVITY] ⚡ WEB ORDER RECEIVED");
                        System.out.println("   ID       : " + saved.getOrderId());
                        System.out.println("   RECEIVER : " + name);
                        System.out.println("   CARGO    : " + drink.getDrinkName() + " x" + qty);
                        System.out.println("   VALUATION: Ksh " + (drink.getPrice() * qty));
                        System.out.println("   STATUS   : DISPATCHED VIA WEB UPLINK\n");

                        sendResponse(exchange, 200, "{\"status\":\"success\",\"orderId\":" + saved.getOrderId() + "}");
                    } else {
                        sendResponse(exchange, 400, "{\"status\":\"error\",\"message\":\"Insufficient stock or invalid data\"}");
                    }
                } catch (Exception e) {
                    String safeMsg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"").replace("\n", " ") : "Unknown Error";
                    sendResponse(exchange, 500, "{\"status\":\"error\",\"message\":\"" + safeMsg + "\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });

        server.setExecutor(null);
        server.start();
        
        System.out.println("\n[BRIDGE] Antigravity Web Interface Sector Active");
        System.out.println("   LOCAL LINK: http://localhost:" + port + "/");
        
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address) {
                        System.out.println("   NETWORK LINK: http://" + addr.getHostAddress() + ":" + port + "/");
                    }
                }
            }
        } catch (Exception e) {
            // Silently skip if network info retrieval fails
        }
        System.out.println("   STATUS: LISTENING ON ALL INTERFACES (0.0.0.0)\n");
    }

    private void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String getValue(String json, String key) {
        int keyIndex = json.indexOf("\"" + key + "\"");
        if (keyIndex == -1) return null;
        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;
        
        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        
        if (json.charAt(start) == '"') {
            // It's a string
            start++;
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        } else {
            // It's a number or boolean
            int endComma = json.indexOf(",", start);
            int endBrace = json.indexOf("}", start);
            int end = -1;
            if (endComma != -1 && endBrace != -1) end = Math.min(endComma, endBrace);
            else if (endComma != -1) end = endComma;
            else if (endBrace != -1) end = endBrace;
            else end = json.length();
            
            return json.substring(start, end).trim();
        }
    }

    public void setHQService(HQService hqService) {
        this.hqService = hqService;
    }

    public static void main(String[] args) {
        try {
            String branch = args.length > 0 ? args[0] : "Mombasa";
            BridgeServer bridge = new BridgeServer(branch);
            bridge.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
