package com.airline;

import java.nio.file.Path;
import java.sql.SQLException;

public class SQLiteConnectionCheck {
    public static void main(String[] args) {
        Path databaseFile = Path.of("airline.db").toAbsolutePath();

        try {
            SQLiteStorage.initialize(databaseFile);

            System.out.println("Таблицы flights и tickets готовы.");
            System.out.println("База: " + databaseFile);
        } catch (SQLException e) {
            System.out.println("Ошибка подготовки базы: " + e.getMessage());
        }
    }
}