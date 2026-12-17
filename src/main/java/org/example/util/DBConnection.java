
package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBConnection {

    private static Connection connection;

    public static Connection getConnection() throws SQLException {

        try {
            if (connection == null || connection.isClosed()) {

                String url = PropertyUtil.getPropertyString();

                Properties properties = new Properties();

                InputStream file = DBConnection.class.getClassLoader()
                        .getResourceAsStream("settings.properties");

                if (file == null) {
                    throw new IOException("settings.properties not found");
                }

                try (file) {
                    properties.load(file);
                }

                String username = properties.getProperty("username");
                String password = properties.getProperty("password");

                connection = DriverManager.getConnection(
                        url, username, password
                );
            }

        } catch (IOException e) {
            throw new SQLException("Unable to read database properties.", e);
        }

        return connection;
    }

    public static void closeConnection() {

        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

