package com.airline;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;

public class MigrateToSQLite {
    public static void main(String[] args) throws Exception {
        Path source = Path.of(
                "E:/AirlineSystem1/airline-data.txt");

        Path database = Path.of(
                "E:/AirlineSystem1/First/airline.db");

        // Читаем и проверяем исходные данные.
        AirlineData original = AirlineStorage.load(source);

        // Проверяем, что целевая база пустая.
        AirlineData existing = SQLiteStorage.load(database);

        if (!existing.getFlights().isEmpty()
                || !existing.getTickets().isEmpty()) {
            throw new IllegalStateException(
                    "База уже содержит данные. Перенос отменён.");
        }

        // Создаём отдельную резервную копию исходного файла.
        Path backup = Files.createTempFile(
                source.getParent(),
                "airline-before-sqlite-",
                ".bak");

        Files.copy(
                source,
                backup,
                StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Резервная копия: " + backup);

        SQLiteStorage.save(
                database,
                original.getFlights(),
                original.getTickets());

        // Читаем обратно и сравниваем все сохраняемые поля.
        AirlineData restored = SQLiteStorage.load(database);

        if (!normalized(original).equals(normalized(restored))) {
            throw new IllegalStateException(
                    "Проверка переноса не пройдена. Исходный файл сохранён.");
        }

        System.out.println("Перенос и сравнение данных: успешно.");
        System.out.println("Рейсов: " + restored.getFlights().size());
        System.out.println("Билетов: " + restored.getTickets().size());
        System.out.println("База: " + database);
    }

    private static ArrayList<String> normalized(AirlineData data) {
        ArrayList<Flight> flights = new ArrayList<>(data.getFlights());

        ArrayList<Ticket> tickets = new ArrayList<>(data.getTickets());

        flights.sort(Comparator.comparing(Flight::getFlightNumber));
        tickets.sort(Comparator.comparing(Ticket::getTicketNumber));

        return AirlineStorage.toLines(flights, tickets);
    }
}