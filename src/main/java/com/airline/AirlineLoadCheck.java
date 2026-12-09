package com.airline;

import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;

public class AirlineLoadCheck {
    public static void main(String[] args) {
        Path file = Path.of("airline-data.txt");
        System.out.println("Читаем: " + file.toAbsolutePath());

        try {
            AirlineData data = AirlineStorage.load(file);

            System.out.println("Рейсов: " + data.getFlights().size());

            for (Flight flight : data.getFlights()) {
                System.out.println(flight);
                System.out.println(
                        "Свободных мест: "
                        + flight.findAvailableSeats().size());
            }

            System.out.println("Билетов: " + data.getTickets().size());

            for (Ticket ticket : data.getTickets()) {
                System.out.println(ticket);
                System.out.println("Состояние места: " + ticket.getSeat());
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка данных: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка даты: " + e.getMessage());
        }
    }
}