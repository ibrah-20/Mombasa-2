import database.DBConnection;
import services.OrderService;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("Testing DB connection...");
        try {
            OrderService os = new OrderService();
            System.out.println("Drinks: " + os.getAllDrinks().size());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
