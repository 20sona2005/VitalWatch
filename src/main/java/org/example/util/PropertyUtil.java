package org.example.util;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyUtil {

    public static String getPropertyString() throws IOException {

        Properties properties = new Properties();

        InputStream file = PropertyUtil.class.getClassLoader()
                .getResourceAsStream("settings.properties");

        if (file == null) {
            throw new IOException("settings.properties file not found");
        }

        try (file) {

            properties.load(file);

            String hostname = properties.getProperty("hostname");
            String port = properties.getProperty("port");
            String database = properties.getProperty("database");

            String url = "jdbc:mysql://" + hostname + ":" + port
                    + "/" + database
                    + "?useSSL=false&allowPublicKeyRetrieval=true";

            return url;
        }
    }
}
