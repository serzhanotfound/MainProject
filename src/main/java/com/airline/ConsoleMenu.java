package com.airline;

import java.util.ArrayList;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ConsoleMenu {

    public void run() {
        Path databaseFile = Path.of("airline.db");
        AirlineRepository repository = new SQLiteStorage();

        ArrayList<Flight> flights;
        ArrayList<Ticket> tickets;
        TicketService service = new TicketService();
        int nextTicketNumber;

        System.out.println("База данных: " + databaseFile);

        if (!Files.isRegularFile(databaseFile)) {
            System.out.println("Файл базы отсутствует или недоступен. Проверь путь.");
            return;
        }

        try {
            AirlineData data = repository.load(databaseFile);

            flights = data.getFlights();
            tickets = data.getTickets();
            nextTicketNumber = findNextTicketNumber(tickets);
        } catch (SQLException e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Некорректные данные: " + e.getMessage());
            return;
        } catch (DateTimeParseException e) {
            System.out.println("Некорректная дата: " + e.getMessage());
            return;
        }

        System.out.println("Загружено рейсов: " + flights.size());
        System.out.println("Загружено билетов: " + tickets.size());
        System.out.println("Следующий номер билета Т: " + nextTicketNumber);

        System.out.println("=== Авиасистема ===");

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        String choice;
        FlightService flightService = new FlightService();

        do {
            System.out.println(
                    "1. Показать все рейсы \n2. Найти рейсы по городу прибытия " +
                            "\n3. Купить билеты \n4. Показать купленные билеты " +
                            "\n5. Отменить Билет \n6. Показать схему мест рейса " +
                            "\n7. Добавить рейсы " +
                            "\n8. Сохранить рейсы " +
                            "\n9. Отменить рейс " + 
                            "\n10. Показать статистику \n0. Выход");
            System.out.println("Выберите действие: ");
            choice = scanner.nextLine().strip();

            switch (choice) {
                case "1" -> {
                    String sortChoice = ConsoleInput.readRequiredText(scanner,
                            "Выберите сортировку: \n1 - по цене \n2 - по времени вылета");
                    if (sortChoice == null) {
                        break;
                    }
                    ArrayList<Flight> sortedFlights = new ArrayList<>(flights); // Создаём копию списка
                    if (sortChoice.equals("1")) {
                        Comparator<Flight> byPrice = (first, second) -> first.getPrice().compareTo(second.getPrice());
                        // first и second — два объекта Flight. Запись со стрелкой называется
                        // лямбда-выражением.

                        sortedFlights.sort(byPrice);
                    } else if (sortChoice.equals("2")) {
                        Comparator<Flight> byDepartureTime = (first, second) -> first.getDepartureTime()
                                .compareTo(second.getDepartureTime());
                        sortedFlights.sort(byDepartureTime);
                    } else {
                        System.out.println("Неизвестный вариант сортировки");
                        break;
                    }
                    for (Flight flight : sortedFlights) {
                        System.out.println(flight);

                    }
                    System.out.println("Всего рейсов: " + sortedFlights.size());
                }
                case "2" -> {
                    try {
                        String destination = readDestination(scanner);
                        System.out.println("Введите дату вылета (например, 2026-10-12): ");
                        LocalDate departureDate = LocalDate.parse(scanner.nextLine().strip());

                        printFlightByDestinationAndDate(flights, destination, departureDate);

                    } catch (DateTimeParseException e) {
                        System.out.println("Неверная дата. Пример: 2026-12-10T14:30");
                    }
                }
                case "3" -> {
                    try {
                        Flight flight = ConsoleInput.readFlightForPurchase(scanner, flights);
                        if (flight == null) {
                            System.out.println("Покупка отменена.");
                            break;
                        }
                        String firstName = ConsoleInput.readRequiredText(scanner, "Введите имя: ");
                        if (firstName == null) {
                            System.out.println("Покупка отменена.");
                            break;
                        }
                        String lastName = ConsoleInput.readRequiredText(scanner, "Введите фамилию: ");
                        if (lastName == null) {
                            System.out.println("Покупка отменена.");
                            break;
                        }

                        printSeatMap(flight);

                        Seat seat = ConsoleInput.readAvailableSeat(scanner, flight);
                        if (seat == null) {
                            System.out.println("Покупка отменена.");
                            break;
                        }
                        Passenger newPassenger = new Passenger(firstName, lastName);

                        System.out.println("=== Проверьте данные покупки ===");
                        System.out.println(flight);
                        System.out.println("Пассажир: " + newPassenger);
                        System.out.println("Место: " + seat.getNumber());
                        System.out.println("К оплате: " + flight.getPrice() + " KZT");

                        if (!ConsoleInput.confirmPurchase(scanner)) {
                            System.out.println("Покупка отменена.");
                            break;
                        }

                        String ticketNumber = "T" + nextTicketNumber;

                        Ticket newTicket = service.buyTicket(ticketNumber, flight, newPassenger, seat.getNumber());

                        tickets.add(newTicket);
                        nextTicketNumber++;

                        System.out.println(newTicket);

                    } catch (NumberFormatException e) {
                        System.out.println("Номер Места нужно вводить целым числом.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    } catch (IllegalStateException e) {
                        System.out.println("Покупка невозможна: " + e.getMessage());
                    }
                }
                case "4" -> {
                    if (tickets.isEmpty()) {
                        System.out.println("Купленных билетов пока нет");
                    } else {
                        System.out.println("Количество билетов - " + tickets.size() + ": ");
                        for (Ticket ticket : tickets) {
                            System.out.println(ticket);
                        }
                    }
                }
                case "5" -> {
                    try {
                        System.out.println("Введите номер билета: ");
                        String ticketNum = scanner.nextLine().strip();
                        Ticket selectedTicket = findTicketByNumber(tickets, ticketNum);
                        if (selectedTicket == null) {
                            throw new IllegalArgumentException("Билет не найден");
                        }

                        selectedTicket.cancel();

                        System.out.println("Билет успешно отменён!");
                        System.out.println(selectedTicket);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    } catch (IllegalStateException e) {
                        System.out.println("Отмена невозможна: " + e.getMessage());
                    }
                }
                case "6" -> {
                    try {
                        System.out.println("Введите номер рейса: ");
                        String flightNum = scanner.nextLine().strip();
                        Flight selectedflight = FlightService.findFlightByNumber(flights, flightNum);
                        if (selectedflight == null) {
                            throw new IllegalArgumentException("Рейс не найден");
                        }

                        printSeatMap(selectedflight);

                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    }
                }
                case "7" -> {
                    try {

                        String flightNumber = ConsoleInput.readNewFlightNumber(scanner, flights);
                        if (flightNumber == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }
                        String departureCity = ConsoleInput.readRequiredText(scanner, "Введите город отправления: ");
                        if (departureCity == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }
                        String arrivalCity = ConsoleInput.readArrivalCity(scanner, departureCity);
                        if (arrivalCity == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }
                        Integer totalSeats = ConsoleInput.readPositiveInt(scanner, "Введите кол-во мест: ");
                        if (totalSeats == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }
                        BigDecimal price = ConsoleInput.readPrice(scanner);
                        if (price == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }
                        LocalDateTime departureDateTime = ConsoleInput.readDepartureDateTime(scanner);
                        if (departureDateTime == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }

                        LocalDateTime arrivalDateTime = ConsoleInput.readArrivalDateTime(scanner, departureDateTime);
                        if (arrivalDateTime == null) {
                            System.out.println("Создание рейса отменено.");
                            break;
                        }

                        Flight newFlight = flightService.createFlight(flightNumber, departureCity, arrivalCity,
                                totalSeats, departureDateTime, price, arrivalDateTime);

                        flights.add(newFlight);

                        System.out.println("Рейс успешно создан.");
                        System.out.println(newFlight);

                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    }
                }
                case "8" -> {
                    try {
                        repository.save(databaseFile, flights, tickets);
                        System.out.println("Все данные сохранены в SQLite.");
                    } catch (SQLException e) {
                        System.out.println("Ошибка сохранения: " + e.getMessage());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    }
                }
                case "9" -> {
                    try {
                        String flightNumber = ConsoleInput.readRequiredText(scanner, "Введите номер рейса: ");
                        if (flightNumber == null) {
                            System.out.println("Отмена рейса отменена.");
                            break;
                        }

                        Flight flight = FlightService.findFlightByNumber(flights, flightNumber);
                        if (flight == null) {
                            throw new IllegalArgumentException("Рейс не найден");
                        }

                        System.out.println(flight);
                        int activeTickets = 0;

                        for (Ticket ticket : tickets) {
                            if (ticket.getFlight() == flight && ticket.getStatus() == TicketStatus.ACTIVE) {
                                activeTickets++;
                            }
                        }
                        System.out.println("При отмене рейса будут отменены билеты: " + activeTickets);

                        if (!ConsoleInput.confirmFlightCancellation(scanner)) {
                            System.out.println("Отмена рейса не подтверждена");
                            break;
                        } else {
                            int cancelledTickets = flightService.cancelFlight(flight, tickets);

                            System.out.println("Рейс отменён.");
                            System.out.println("Отменено билетов: " + cancelledTickets);
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    } catch (IllegalStateException e) {
                        System.out.println("Отмена невозможна: " + e.getMessage());
                    }
                }
                case "10" -> {
                    List<Flight> availableFlights = flightService.findFlightsForSale(flights);
                    System.out.println("===== Доступных для покупки рейсов =====");
                    for(Flight flight : availableFlights){
                        System.out.println(flight);
                    }

                    Map<String, Long> flightsByCity = flightService.countFlightsByDestination(availableFlights);

                    System.out.println("==== Доступные рейсы по городам прибытия: ====");
                    flightsByCity.forEach((city, count) -> System.out.println(city + " - " + count));

                    BigDecimal total = service.calculateActiveTicketsTotal(tickets);
                    System.out.println(" === Общая стоимость действующих билетов: " + total + " KZT ===");
                }
                case "0" -> {
                    System.out.println("Завершено!");
                }
                default -> {
                    System.out.println("Неизвестная команда. Выберите 1, 2 или 0.");
                }
            }
        } while (!choice.equals("0"));

        scanner.close();
    }

    private static void printFlightByDestinationAndDate(
            ArrayList<Flight> flights,
            String destination,
            LocalDate departureDate) {

        boolean found = false;
        for (Flight flight : flights) {
            LocalDate flightDate = flight.getDepartureTime().toLocalDate();
            if (flight.getArrivalCity().equalsIgnoreCase(destination) && flightDate.equals(departureDate)) {
                System.out.println(flight);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Рейсы в город " + destination + " на " + departureDate + " не найдено.");
        }
    }

    private static String readDestination(Scanner scanner) {

        String destination;

        do {

            System.out.print("Введите город прибытия: ");
            destination = scanner.nextLine().strip(); // nextLine() - ждет ввода и нажатия Enter, затем возвращает
                                                      // введенную строку.
                                                      // strip() - удаляет пробелы по краям

            if (destination.isBlank()) {
                System.out.println("Пустой запрос, пожалуйста введите название города!");
            }
        } while (destination.isBlank());
        return destination;
    }

    private static Ticket findTicketByNumber(ArrayList<Ticket> tickets, String ticketNumber) {

        return SearchUtils.findByNumber(tickets, ticketNumber, ticket -> ticket.getTicketNumber());
    
    }

    private static int findNextTicketNumber(ArrayList<Ticket> tickets) {
        int maxNumber = 0;
        for (Ticket ticket : tickets) {
            String ticketNumber = ticket.getTicketNumber();

            if (!ticketNumber.toLowerCase().startsWith("t")) {
                throw new IllegalArgumentException("Ошибка в данных номера билета: " + ticketNumber);
            }

            int number = Integer.parseInt(ticketNumber.substring(1));
            if (number <= 0) {
                throw new IllegalArgumentException("Номер билета должен быть положительным: " + ticketNumber);
            }

            if (number > maxNumber) {
                maxNumber = number;
            }
        }
        if (maxNumber == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Нумерация билетов исчерпана");
        }
        return maxNumber + 1;
    }

    private static void printSeatMap(Flight flight) {
        System.out.println("\n=== Схема мест рейса " + flight.getFlightNumber() + " ===");
        System.out.printf("%-12s%-12s%-12s    %-12s%-12s%-12s%n",
                "A", "B", "C", "D", "E", "F");

        for (int number = 1; number <= flight.getTotalSeats(); number++) {
            Seat seat = flight.findSeatByNumber(number);

            String status = seat.isBooked() ? "занято" : "своб.";
            String cell = "[" + number + " " + status + "]";

            System.out.printf("%-12s", cell);
            if (number % 6 == 3) {
                System.out.print("    ");
            }

            // После шестого места начинаем новый ряд.
            if (number % 6 == 0) {
                System.out.println();
            }
        }

        // Завершаем строку, если последний ряд неполный.
        if (flight.getTotalSeats() % 6 != 0) {
            System.out.println();
        }

        System.out.println();
    }

}
