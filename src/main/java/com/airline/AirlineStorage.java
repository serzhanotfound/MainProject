package com.airline;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class AirlineStorage {
    public static ArrayList<String> toLines(ArrayList<Flight> flights, ArrayList<Ticket> tickets){
        ArrayList<String> data = new ArrayList<>();
        data.add("AIRLINE_V1");
        data.add("FLIGHTS " + flights.size());
        data.addAll(FlightStorage.toLines(flights));

        data.add("TICKETS " + tickets.size());
        data.addAll(TicketStorage.toLines(tickets));

        return data;
    }

    public static void save(Path file, ArrayList<Flight> flights, ArrayList<Ticket> tickets) throws IOException {
        ArrayList<String> data = toLines(flights, tickets);

        Path target = file.toAbsolutePath();

        Path temporary = Files.createTempFile(target.getParent(), "airline-", ".tmp");

        Files.write(temporary, data, StandardCharsets.UTF_8);

        Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    public static AirlineData load(Path file) throws IOException {
        
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if(lines.size() < 3 || !lines.get(0).equals("AIRLINE_V1")){
            throw new IllegalArgumentException("Неверный формат или версия данных.");
        }
        
        int flightCount = readCount(lines.get(1), "FLIGHTS");
        
        if(flightCount > (lines.size() - 3) / 6){
            throw new IllegalArgumentException("Недостаточно строк для указанного количества рейсов.");
        }

        int ticketsHeaderIndex = 2 + flightCount * 6;
        int ticketCount = readCount(lines.get(ticketsHeaderIndex), "TICKETS");

        int ticketsStart = ticketsHeaderIndex + 1;
        int ticketsLines = lines.size() - ticketsStart;

        if (ticketsLines % 7 != 0 || ticketCount != ticketsLines / 7) {
            throw new IllegalArgumentException("Количество строк билетов не соответствует заголовку.");
        }
        
        ArrayList<Flight> loadedFlights = FlightStorage.fromLines(
            lines.subList(2, ticketsHeaderIndex));

        ArrayList<Ticket> loadedTickets = TicketStorage.fromLines(
            lines.subList(ticketsStart, lines.size()),
            loadedFlights);

        return new AirlineData(loadedFlights, loadedTickets);
    }

    private static int readCount(String header, String section){
        String[] parts = header.split(" ", -1);

        if(parts.length != 2 || !parts[0].equals(section)){
             throw new IllegalArgumentException("Неверный заголовок раздела: " + header);
        }
        int count = Integer.parseInt(parts[1]);

        if(count < 0){
            throw new IllegalArgumentException("Количество записей не может быть отрицательным.");
        }
        return count;
    }
}
