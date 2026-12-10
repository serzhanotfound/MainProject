package com.airline;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class ConsoleInput {
    public static String readRequiredText(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt + "\n0 - Отмена");
            String input = scanner.nextLine().strip();
            if (input.equals("0")) {
                return null;
            }
            if (input.isBlank()) {
                System.out.println("Текст не должен быть пустым");
                continue;
            }
            return input;
        }
    }

    public static Integer readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt + "\n0 - Отмена");
            String input = scanner.nextLine().strip();
            if (input.equals("0")) {
                return null;
            }
            try {
                int totalSeat = Integer.parseInt(input);
                if (totalSeat <= 0) {
                    System.out.println("Число должно быть больше нуля.");
                    continue;
                }
                return totalSeat;
            } catch (NumberFormatException e) {
                System.out.println("Введите целое положительное число или 0 для отмены");
            }

        }
    }

    public static BigDecimal readPrice(Scanner scanner) {
        while (true) {
            System.out.println("Введите цену, например 25000.50. 0 — отмена:");
            String input = scanner.nextLine().strip();
            if (input.equals("0")) {
                return null;
            }
            try {
                BigDecimal price = new BigDecimal(input);
                if (price.compareTo(BigDecimal.ZERO) <= 0 || price.scale() > 2) {
                    System.out.println("Цена должна быть положительной и иметь не более двух знаков после точки.");
                    continue;
                }
                return price.setScale(2);
            } catch (NumberFormatException e) {
                System.out.println("Неверный формат (пример: 25000.50)");
            }
        }
    }

    public static LocalDateTime readDepartureDateTime(Scanner scanner) {

        while (true) {
            System.out.println("Введите дату отправления (пример: 2026-12-20T20:45): " +
                    "\n0 - Отмена");
            String input = scanner.nextLine().strip();
            if (input.equals("0")) {
                return null;
            }
            try {
                LocalDateTime departureTime = LocalDateTime.parse(input);
                if (!departureTime.isAfter(LocalDateTime.now())) {
                    System.out.println("Дата и время должны быть в будущем!");
                    continue; // начинает следующую попытку ввода
                }
                return departureTime;

            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат. Пример: 2026-12-10T14:30");
            }
        }
    }

    public static String readNewFlightNumber(Scanner scanner, ArrayList<Flight> flights) {
        while (true) {
            String flightNumber = readRequiredText(scanner, "Введите номер рейса: ");

            if (flightNumber == null) {
                return null;
            }
            if (FlightService.findFlightByNumber(flights, flightNumber) != null) {
                System.out.println("Рейс с таким номером уже существует.");
                continue;
            }
            return flightNumber;
        }
    }

    public static String readArrivalCity(Scanner scanner, String departureCity) {
        while (true) {
            String arrivalCity = readRequiredText(scanner, "Введите город прибытия: ");
            if (arrivalCity == null) {
                return null;
            }
            if (arrivalCity.equalsIgnoreCase(departureCity)) {
                System.out.println("Города отправления и прибытия должны различаться.");
                continue;
            }
            return arrivalCity;
        }
    }

    public static Flight readFlightForPurchase(Scanner scanner, ArrayList<Flight> flights) {
        while (true) {
            String flightNumber = readRequiredText(scanner, "Введите номер рейса: ");
            if (flightNumber == null) {
                return null;
            }
            Flight flight = FlightService.findFlightByNumber(flights, flightNumber);
            if (flight == null) {
                System.out.println("Рейс не найден. Введите другой номер.");
                continue;
            }
            if (flight.getStatus() == FlightStatus.CANCELLED) {
                System.out.println("Рейс отменён. Выберите другой рейс.");
                continue;
            }
            if (!flight.getDepartureTime().isAfter(LocalDateTime.now())) {
                System.out.println("Рейс уже не активен");
                continue;
            }
            return flight;
        }
    }

    public static Seat readAvailableSeat(Scanner scanner, Flight flight) {
        while (true) {
            Integer seatNumber = readPositiveInt(scanner, "Введите номер места: ");
            if (seatNumber == null) {
                return null;
            }
            Seat seat = flight.findSeatByNumber(seatNumber);
            if (seat == null) {
                System.out.println("Такого места нет. Введите другой номер.");
                continue;
            }
            if (seat.isBooked()) {
                System.out.println("Данное место уже занято, выберите другое место!");
                continue;
            }
            return seat;
        }
    }

    public static boolean confirmPurchase(Scanner scanner) {
        while (true) {
            System.out.println("1 — подтвердить покупку, 0 — отменить");
            String input = scanner.nextLine().strip();
            if (input.equals("1")) {
                return true;
            } else if (input.equals("0")) {
                return false;
            } else {
                System.out.println("Неправильный ввод. Введите 1 или 0");
                continue;
            }
        }
    }

    public static LocalDateTime readArrivalDateTime(Scanner scanner, LocalDateTime departureDateTime) {
        while (true) {
            System.out.println("Введите дату прибытия (пример: 2026-12-20T20:45): " + "\n0 - Отмена");
            String input = scanner.nextLine().strip();

            if (input.equals("0")) {
                return null;
            }
            try {
                LocalDateTime arrivalDateTime = LocalDateTime.parse(input);
                if (!arrivalDateTime.isAfter(departureDateTime)) {
                    System.out.println("Прибытие должно быть позже отправления.");
                    continue;
                }
                return arrivalDateTime;
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат. Пример: 2026-12-10T14:30");
            }
        }
    }

    public static boolean confirmFlightCancellation(Scanner scanner){
        while (true) {
            System.out.println("1 — подтвердить отмену рейса, 0 — назад");
            String input = scanner.nextLine().strip();
            if (input.equals("1")) {
                return true;
            } else if (input.equals("0")) {
                return false;
            } else {
                System.out.println("Неправильный ввод. Введите 1 или 0");
                continue;
            }
        }
    }

}
