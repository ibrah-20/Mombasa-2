package database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * DataUpdater — A utility class to execute the update_drinks.sql script.
 */
public class DataUpdater {

    public static void main(String[] args) {
        String sqlFile = "database/update_drinks.sql";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             BufferedReader reader = new BufferedReader(new FileReader(sqlFile))) {

            String script = reader.lines().collect(Collectors.joining("\n"));
            String[] commands = script.split(";");

            System.out.println("[DATA] Running update script: " + sqlFile);
            for (String cmd : commands) {
                String trimmed = cmd.trim();
                if (!trimmed.isEmpty()) {
                    st.execute(trimmed);
                }
            }
            System.out.println("[SUCCESS] Database updated with new drink varieties and pricing.");

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to update database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
