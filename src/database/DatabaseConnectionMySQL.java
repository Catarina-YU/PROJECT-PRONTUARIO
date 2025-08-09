package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionMySQL implements IConnection {
    private Connection connection;
    private final DatabaseConfig config;

    public DatabaseConnectionMySQL() {
        this.config = new DatabaseConfig();
    }

    @Override
    public Connection getConnection() {
        if (connection == null) {
            try {
                String url = "jdbc:mysql://" +
                    config.getAddress() + ":" +
                    config.getPort() + "/" +
                    config.getName();
                connection = DriverManager.getConnection(url, config.getUser(), config.getPassword());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return connection;
    }

    @Override
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();	
        }
    }
}
