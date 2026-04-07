package org.example.utils;

import java.io.InputStream;
import java.util.Properties;

public class GridConfig {
    private static Properties properties = new Properties();

    static {
        try (InputStream input = GridConfig.class.getClassLoader()
                .getResourceAsStream("grid.properties")) {
            if (input == null) {
                properties.setProperty("grid.url", "http://localhost:4444");
                properties.setProperty("test.timeout", "60");
                properties.setProperty("retry.count", "2");
            } else {
                properties.load(input);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getGridUrl() {
        return properties.getProperty("grid.url");
    }

    public static int getTimeout() {
        return Integer.parseInt(properties.getProperty("test.timeout"));
    }

    public static int getRetryCount() {
        return Integer.parseInt(properties.getProperty("retry.count"));
    }
}
