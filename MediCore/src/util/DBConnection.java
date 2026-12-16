package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections. Settings are read from db.properties (project root),
 * so students only edit that file - not the Java code.
 */
public class DBConnection {

    private static final Properties props = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Could not read db.properties, using default settings.");
        }
    }

    // Returns a NEW connection each time. Callers close it using try-with-resources.
    public static Connection getConnection() throws SQLException {
        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/medicore");
        String user = props.getProperty("db.user", "root");
        String password = props.getProperty("db.password", "root");
        return DriverManager.getConnection(url, user, password);
    }
}
