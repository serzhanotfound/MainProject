package com.airline;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class SQLiteStorageCheck {
    public static void main(String[] args)
            throws IOException, SQLException {

        Path database = Files.createTempDirectory("airline-check-").resolve("test.db");
        
        AirlineRepository repository = new SQLiteStorage();

        BigDecimal price = new BigDecimal("25000.50");

        Flight flight = new Flight(
                "CHECK101", "Алматы", "Астана", 2,
                LocalDateTime.parse("2026-12-21T13:40"), price,
                LocalDateTime.parse("2026-12-21T15:00"));

        Passenger passenger = new Passenger("Алия", "Омарова");
        TicketService service = new TicketService();

        Ticket first = service.buyTicket("T1", flight, passenger, 1);
        first.cancel();

        Ticket second = service.buyTicket("T2", flight, passenger, 1);

        ArrayList<Flight> flights = new ArrayList<>();
        flights.add(flight);

        ArrayList<Ticket> tickets = new ArrayList<>();
        tickets.add(first);
        tickets.add(second);

        repository.save(database, flights, tickets);

        verify(repository.load(database), price);
        System.out.println("Сохранение и загрузка: успешно.");

        // Намеренно создаём конфликт для проверки ограничений БД.
        ArrayList<Ticket> invalidTickets = new ArrayList<>(tickets);

        invalidTickets.add(Ticket.restore(
                "T3", flight, passenger, flight.findSeatByNumber(1),
                price, TicketStatus.ACTIVE));

        boolean rejected = false;

        try {
            repository.save(database, flights, invalidTickets);
        } catch (SQLException e) {
            rejected = true;
            System.out.println("Конфликт отклонён: " + e.getMessage());
        }

        require(rejected, "База пропустила два действующих билета на место.");

        // После неудачного сохранения прежние данные должны остаться.
        verify(repository.load(database), price);

        System.out.println("Откат сохранения: успешно.");
        System.out.println("Тестовая база: " + database);
    }

    private static void verify(AirlineData data, BigDecimal price) {
        require(data.getFlights().size() == 1, "Неверное количество рейсов.");
        require(data.getTickets().size() == 2, "Неверное количество билетов.");

        Flight flight = data.getFlights().get(0);

        require(flight.findSeatByNumber(1).isBooked(), "Место №1 должно быть занято.");
        require(!flight.findSeatByNumber(2).isBooked(), "Место №2 должно быть свободно.");

        for (Ticket ticket : data.getTickets()) {
            require(ticket.getFlight() == flight, "Нарушена ссылка на рейс.");
            require(ticket.getSeat() == flight.findSeatByNumber(1),
                    "Нарушена ссылка на место.");
            require(ticket.getPriceAtPurchase().compareTo(price) == 0,
                    "Неверная цена покупки.");

            if (ticket.getTicketNumber().equals("T1")) {
                require(ticket.getStatus() == TicketStatus.CANCELLED,
                        "T1 должен быть отменён.");
            } else if (ticket.getTicketNumber().equals("T2")) {
                require(ticket.getStatus() == TicketStatus.ACTIVE,
                        "T2 должен быть действующим.");
            } else {
                throw new IllegalStateException("Загрузился неожиданный билет.");
            }
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}