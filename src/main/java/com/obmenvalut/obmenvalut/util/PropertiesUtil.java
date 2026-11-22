package com.obmenvalut.obmenvalut.util;

import com.obmenvalut.exeption.ConnectionManagerException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class PropertiesUtil {
    // через него будет оперировать с файлом application.properties
    private static Properties PROPERTIES = new Properties();

    // при вервой инициализации класса загрузим все свойства
    static {
        loadProperties();
    }

    private PropertiesUtil() {
    }

    public static String getValue(String key) {
        return PROPERTIES.getProperty(key);
    }

    // считываем application.properties
    private static void loadProperties() {
        InputStream inputStream = PropertiesUtil.class.getClassLoader().getResourceAsStream("application.properties");

        if (inputStream == null) {
            throw new IllegalStateException("Файл application.properties не найден в classpath!");
        }

        try {
            PROPERTIES.load(inputStream);
        } catch (IOException e) {
            throw new ConnectionManagerException(e);
        }

    }
}
