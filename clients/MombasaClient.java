package clients;

/**
 * MombasaClient — Branch client for the Mombasa office.
 *
 * Usage:
 *   java -cp .:mysql-connector-java.jar clients.MombasaClient
 *
 * Make sure HQServer is running before starting this client.
 */
public class MombasaClient extends BaseBranchClient {

    public MombasaClient() {
        super("Mombasa");
    }

    // Uncomment and set the actual HQ machine IP if running across a network:
     @Override
     protected String getHQHost() { return "192.168.8.111"; }

    public static void main(String[] args) {
        new MombasaClient().run();
    }
}
