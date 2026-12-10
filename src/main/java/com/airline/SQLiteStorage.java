package com.airline;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.sqlite.SQLiteConfig;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Locale;

public class SQLiteStorage implements AirlineRepository {

    private static Connection openConnection(Path file)
            throws SQLException {

        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);

        String url = "jdbc:sqlite:" + file.toAbsolutePath();

        return DriverManager.getConnection(url, config.toProperties());
    }

    public static void initialize(Path file) throws SQLException {
        try (Connection connection = openConnection(file);
                Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS flights (
                        flight_number TEXT PRIMARY KEY COLLATE NOCASE,
                        departure_city TEXT NOT NULL,
                        arrival_city TEXT NOT NULL,
                        total_seats INTEGER NOT NULL CHECK (total_seats > 0),
                        departure_time TEXT NOT NULL,
                        price_minor INTEGER NOT NULL CHECK (price_minor > 0),
                        arrival_time TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'SCHEDULED'
                            CHECK (status IN ('SCHEDULED', 'CANCELLED'))
                    ) STRICT;
                    """);
            ensureArrivalTimeColumn(connection);
            ensureFlightStatusColumn(connection);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS tickets (
                        ticket_number TEXT PRIMARY KEY COLLATE NOCASE,
                        flight_number TEXT NOT NULL COLLATE NOCASE,
                        seat_number INTEGER NOT NULL CHECK (seat_number > 0),
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        price_at_purchase_minor INTEGER NOT NULL
                            CHECK (price_at_purchase_minor > 0),
                        status TEXT NOT NULL
                            CHECK (status IN ('ACTIVE', 'CANCELLED')),
                        FOREIGN KEY (flight_number)
                            REFERENCES flights(flight_number)
                    ) STRICT;
                    """);

            statement.executeUpdate("""
                    CREATE UNIQUE INDEX IF NOT EXISTS uq_tickets_active_seat
                    ON tickets (flight_number, seat_number)
                    WHERE status = 'ACTIVE';
                    """);
        }
    }

    @Override
    public void save(
            Path file,
            ArrayList<Flight> flights,
            ArrayList<Ticket> tickets) throws SQLException {

        if (flights == null || tickets == null) {
            throw new IllegalArgumentException("Списки данных должны быть указаны.");
        }

        initialize(file);

        try (Connection connection = openConnection(file)) {
            connection.setAutoCommit(false);

            try {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate("DELETE FROM tickets");
                    statement.executeUpdate("DELETE FROM flights");
                }

                insertFlights(connection, flights);
                insertTickets(connection, tickets);

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    private static void insertFlights(
            Connection connection,
            ArrayList<Flight> flights) throws SQLException {

        String sql = """
                INSERT INTO flights (
                    flight_number, departure_city, arrival_city,
                    total_seats, departure_time, price_minor, arrival_time, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Flight flight : flights) {
                statement.setString(1, flight.getFlightNumber());
                statement.setString(2, flight.getDepartureCity());
                statement.setString(3, flight.getArrivalCity());
                statement.setInt(4, flight.getTotalSeats());
                statement.setString(5, flight.getDepartureTime().toString());
                statement.setLong(6, toMinorUnits(flight.getPrice()));
                statement.setString(7, flight.getArrivalTime().toString());
                statement.setString(8, flight.getStatus().name());

                statement.executeUpdate();
            }
        }
    }

    private static void insertTickets(
            Connection connection,
            ArrayList<Ticket> tickets) throws SQLException {

        String sql = """
                INSERT INTO tickets (
                    ticket_number, flight_number, seat_number,
                    first_name, last_name, price_at_purchase_minor, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Ticket ticket : tickets) {
                statement.setString(1, ticket.getTicketNumber());
                statement.setString(2, ticket.getFlight().getFlightNumber());
                statement.setInt(3, ticket.getSeat().getNumber());
                statement.setString(4, ticket.getPassenger().getFirstName());
                statement.setString(5, ticket.getPassenger().getLastName());
                statement.setLong(6, toMinorUnits(ticket.getPriceAtPurchase()));
                statement.setString(7, ticket.getStatus().name());

                statement.executeUpdate();
            }
        }
    }

    private static long toMinorUnits(BigDecimal amount) {
        try {
            return amount.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Цена не помещается в допустимый диапазон хранения.", e);
        }
    }

    private static ArrayList<Flight> readFlights(Connection connection) throws SQLException {

        ArrayList<Flight> flights = new ArrayList<>();
        HashSet<String> flightNumbers = new HashSet<>();

        String sql = """
                SELECT flight_number, departure_city, arrival_city,
                       total_seats, departure_time, price_minor, arrival_time, status
                FROM flights
                ORDER BY flight_number
                """;

        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                long seatCount = result.getLong("total_seats");

                if (seatCount <= 0 || seatCount > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException(
                            "Некорректное количество мест: " + seatCount);
                }
                String arrivalText = result.getString("arrival_time");

                if (arrivalText == null || arrivalText.isBlank()) {
                    throw new IllegalArgumentException(
                            "Для рейса " + result.getString("flight_number")
                                    + " не указано время прибытия.");
                }

                Flight flight = new Flight(
                        result.getString("flight_number"),
                        result.getString("departure_city"),
                        result.getString("arrival_city"),
                        (int) seatCount,
                        LocalDateTime.parse(result.getString("departure_time")),
                        BigDecimal.valueOf(result.getLong("price_minor"), 2),
                        LocalDateTime.parse(arrivalText));

                FlightStatus savedStatus = FlightStatus.valueOf(result.getString("status"));

                if (savedStatus == FlightStatus.CANCELLED) {
                    flight.cancel();
                }

                String normalizedNumber = flight.getFlightNumber().toUpperCase(Locale.ROOT);

                if (!flightNumbers.add(normalizedNumber)) {
                    throw new IllegalArgumentException(
                            "Повторный номер рейса: " + flight.getFlightNumber());
                }

                flights.add(flight);
            }
        }

        return flights;
    }

    private static ArrayList<Ticket> readTickets(
            Connection connection,
            ArrayList<Flight> flights) throws SQLException {

        ArrayList<Ticket> tickets = new ArrayList<>();
        HashSet<String> ticketNumbers = new HashSet<>();
        HashSet<Seat> activeSeats = new HashSet<>();

        String sql = """
                SELECT ticket_number, flight_number, seat_number,
                       first_name, last_name, price_at_purchase_minor, status
                FROM tickets
                ORDER BY ticket_number
                """;

        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                String ticketNumber = result.getString("ticket_number");
                String flightNumber = result.getString("flight_number");

                Flight flight = FlightService.findFlightByNumber(flights, flightNumber);

                if (flight == null) {
                    throw new IllegalArgumentException(
                            "Не найден рейс для билета: " + flightNumber);
                }

                long seatNumber = result.getLong("seat_number");

                if (seatNumber <= 0 || seatNumber > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException(
                            "Некорректный номер места: " + seatNumber);
                }

                Seat seat = flight.findSeatByNumber((int) seatNumber);

                if (seat == null) {
                    throw new IllegalArgumentException(
                            "На рейсе " + flightNumber
                                    + " нет места №" + seatNumber);
                }

                Passenger passenger = new Passenger(
                        result.getString("first_name"),
                        result.getString("last_name"));

                TicketStatus status = TicketStatus.valueOf(result.getString("status"));

                if (status == TicketStatus.ACTIVE && flight.getStatus() == FlightStatus.CANCELLED) {
                    throw new IllegalArgumentException("У отменённого рейса " + flight.getFlightNumber() + 
                                                        " обнаружен действующий билет.");
                }

                Ticket ticket = Ticket.restore(
                        ticketNumber,
                        flight,
                        passenger,
                        seat,
                        BigDecimal.valueOf(
                                result.getLong("price_at_purchase_minor"), 2),
                        TicketStatus.valueOf(result.getString("status")));

                String normalizedNumber = ticket.getTicketNumber().toUpperCase(Locale.ROOT);

                if (!ticketNumbers.add(normalizedNumber)) {
                    throw new IllegalArgumentException(
                            "Повторный номер билета: " + ticketNumber);
                }

                if (ticket.getStatus() == TicketStatus.ACTIVE) {
                    if (seat.isBooked() || !activeSeats.add(seat)) {
                        throw new IllegalArgumentException(
                                "Конфликт билетов: рейс " + flightNumber
                                        + ", место №" + seatNumber);
                    }
                }

                tickets.add(ticket);
            }
        }

        for (Seat seat : activeSeats) {
            seat.book();
        }

        return tickets;
    }

    @Override
    public AirlineData load(Path file) throws SQLException {
        initialize(file);

        try (Connection connection = openConnection(file)) {
            connection.setAutoCommit(false);

            try {
                ArrayList<Flight> flights = readFlights(connection);
                ArrayList<Ticket> tickets = readTickets(connection, flights);

                AirlineData data = new AirlineData(flights, tickets);

                connection.commit();
                return data;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    private static void ensureArrivalTimeColumn(Connection connection)
            throws SQLException {

        boolean columnExists = false;

        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("PRAGMA table_info(flights)")) {

            while (result.next()) {
                if ("arrival_time".equals(result.getString("name"))) {
                    columnExists = true;
                    break;
                }
            }
        }

        if (!columnExists) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "ALTER TABLE flights ADD COLUMN arrival_time TEXT");
            }
        }
    }

    private static void ensureFlightStatusColumn(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("PRAGMA table_info(flights)")) {

            while (result.next()) {
                if ("status".equals(result.getString("name"))) {
                    return;
                }
            }
        }

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    ALTER TABLE flights
                    ADD COLUMN status TEXT NOT NULL DEFAULT 'SCHEDULED'
                        CHECK (status IN ('SCHEDULED', 'CANCELLED'))
                    """);
        }
    }
}