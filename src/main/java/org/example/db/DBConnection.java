package org.example.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Паттерн SINGLETON: один объект с настройками базы, файл db.properties читается один раз. */
public final class DBConnection {

    private static DBConnection instance;
    private final Properties props = new Properties();

    private DBConnection() {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Не найден src/main/resources/db.properties.\n"
                        + "Скопируйте db.properties.example в db.properties и впишите свой пароль.");
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать db.properties", e);
        }
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /** Новое соединение; закрывается через try-with-resources в репозиториях. */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(props.getProperty("db.url"),
                props.getProperty("db.user"), props.getProperty("db.password"));
    }
}
