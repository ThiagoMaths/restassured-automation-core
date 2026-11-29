package com.thiagobarbosa.api.base;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static final Properties properties = new Properties();

    static {
        try(InputStream inputStream = SpecsBuilder.class.getClassLoader().getResourceAsStream("config.properties")){
            if(inputStream != null){
                properties.load(inputStream);
            }
        } catch (IOException e){
            throw new RuntimeException("Error",e);
        }
    }

    public static String getBaseUrl(){
        return required("base.url", "API_BASE_URL");
    }

    public static String getToken(){
        return required("api.token", "API_TOKEN");
    }

    private static String required(String key, String environmentName) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) value = System.getenv(environmentName);
        if (value == null || value.isBlank()) value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing configuration: " + key + " (or " + environmentName + ")");
        }
        return value;
    }
}
