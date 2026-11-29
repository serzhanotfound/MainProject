import java.util.ArrayList;
import java.util.IllegalFormatException;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;

public class App {
    public static void main(String[] args) {
        ArrayList<Flight> flights = new ArrayList<>();
        ArrayList<Ticket> tickets;
        int nextTicketNumber;
        TicketService service = new TicketService();
        Passenger passenger = new Passenger("Алия", "Омарова");

        Path flightsFile = Path.of("flights.txt");
        Path ticketsFile = Path.of("tickets.txt");

        try{
            flights = FlightStorage.load(flightsFile);
        } catch(NoSuchFileException e){
            flights = new ArrayList<>();
            System.out.println("Файл рейсов пока нет. Расписане пуст");
        } catch(IOException e){
            System.out.println("Ошибка чтения рейсво: " + e.getMessage());
        } catch(IllegalArgumentException e){
            System.out.println("Некорректные данные рейсов: " + e.getMessage());
        } catch(DateTimeParseException e){
            System.out.println("Некорректная дата в файле рейсов" + e.getMessage());
            return;
        }

        System.out.println("Загружено рейсов");

        try{
            tickets = TicketStorage.load(ticketsFile, flights);
            nextTicketNumber = findNextTicketNumber(tickets);
        } catch(NoSuchFileException e){
            tickets = new ArrayList<>();
            nextTicketNumber = 1;
            System.out.println("Файл билетов пока нет. ");
        } catch(IOException e){
            System.out.println("Ошибка чтения билетов: " + e.getMessage());
            return;
        } catch(IllegalArgumentException e){
            System.out.println("Некорректные данные билетов: " + e.getMessage());
            return;
        }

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
                            "\n5. Отменить Билет \n6. Показать свободные места " +
                            "\n7. Добавить рейсы " +
                            "\n8. Сохранить рейсы \n0. Выход");
            System.out.println("Выберите действие: ");
            choice = scanner.nextLine().strip();

            switch (choice) {
                case "1" -> {
                    for (Flight flight : flights) { // «для каждого рейса flight из списка flights выполнить тело цикла»
                        System.out.println(flight);

                    }
                    System.out.println("Всего рейсов: " + flights.size());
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
                        System.out.println("Номер рейса: ");
                        String flightNum = scanner.nextLine().strip();
                        Flight newFlight = FlightService.findFlightByNumber(flights, flightNum);
                        if (newFlight == null) {
                            throw new IllegalArgumentException("Рейс не найден!");
                        }

                        System.out.println("Имя: ");
                        String firstName = scanner.nextLine().strip();
                        System.out.println("Фамилия: ");
                        String lastName = scanner.nextLine().strip();

                        Passenger newPassenger = new Passenger(firstName, lastName);

                        System.out.println("Введите номер места: ");
                        int seatNumber = Integer.parseInt(scanner.nextLine().strip());

                        String ticketNumber = "T" + nextTicketNumber;

                        Ticket newTicket = service.buyTicket(ticketNumber, newFlight, newPassenger, seatNumber);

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

                        ArrayList<Seat> availableSeats = selectedflight.findAvailableSeats();
                        if (availableSeats.isEmpty()) {
                            System.out.println("Нету свободных мест");
                        } else {
                            System.out.println("Свободных мест: " + availableSeats.size());

                            for (Seat seat : availableSeats) {
                                System.out.println(seat);
                            }
                        }

                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    }
                }
                case "7" -> {
                    try {
                        System.out.println("Введите дату и время отправки (например 2026-12-10T14:30): ");
                        LocalDateTime departureTime = LocalDateTime.parse(scanner.nextLine().strip());
                        System.out.println("Введите номер рейса: ");
                        String flightNumber = scanner.nextLine().strip();
                        if (FlightService.findFlightByNumber(flights, flightNumber) != null) {
                            throw new IllegalArgumentException("Рейс с таким номером уже существует");
                        }
                        System.out.println("Введите город отправления: ");
                        String departureCity = scanner.nextLine().strip();
                        System.out.println("Введите город прибытия: ");
                        String arrivalCity = scanner.nextLine().strip();
                        System.out.println("Введите количество мест: ");
                        int totalSeats = Integer.parseInt(scanner.nextLine().strip());
                        System.out.println("Введите цену: ");
                        BigDecimal price = new BigDecimal(scanner.nextLine().strip());

                        Flight newFlight = flightService.createFlight(flightNumber, departureCity, arrivalCity,
                                totalSeats, departureTime, price);
                        flights.add(newFlight);

                        System.out.println("Рейс успешно создан");
                        System.out.println(newFlight);
                    } catch (NumberFormatException e) {
                        System.out.println("Количество мест нужно вводить целым числом, а Цену через двумя нолями");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка данных: " + e.getMessage());
                    } catch (DateTimeParseException e) {
                        System.out.println("Неверная дата. Пример: 2026-12-10T14:30");
                    }
                }
                case "8" -> {
                    try {
                        FlightStorage.save(flightsFile, flights);
                        TicketStorage.save(ticketsFile, tickets);
                        System.out.println("Рейсы и билеты успешно сохранены!");
                    } catch (IOException e) {
                        System.out.println("Ошибка при сохранений рейсов: " + e.getMessage());
                    }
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
        for (Ticket ticket : tickets) {
            if (ticket.getTicketNumber().equalsIgnoreCase(ticketNumber)) {
                return ticket;
            }
        }
        return null;
    }

    private static int findNextTicketNumber(ArrayList<Ticket> tickets){
        int maxNumber = 0;
        for(Ticket ticket : tickets) {
            String ticketNumber = ticket.getTicketNumber();

            if(!ticketNumber.toLowerCase().startsWith("t")){
                throw new IllegalArgumentException("Ошибка в данных номера билета: " + ticketNumber);
            }

            int number = Integer.parseInt(ticketNumber.substring(1));
            if(number <= 0){
                throw new IllegalArgumentException("Номер билета должен быть положительным: " + ticketNumber);
            }

            if(number > maxNumber){
                maxNumber = number;
            }
        }
        if(maxNumber == Integer.MAX_VALUE){
            throw new IllegalArgumentException("Нумерация билетов исчерпана");
        }
        return maxNumber + 1;
    }
}
