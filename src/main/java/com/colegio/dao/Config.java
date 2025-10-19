package com.colegio.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
                System.out.println("Archivo de configuración cargado correctamente.");
            } else {
                System.err.println("No se encontró config.properties");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String get(String key, String def) {
        return props.getProperty(key, def);
    }
}
