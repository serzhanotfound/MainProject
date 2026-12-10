package com.airline;

import java.util.ArrayList;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.Duration;

public class Flight {
    private String flightNumber;
    private String departureCity;
    private String arrivalCity;
    private int totalSeats;
    private ArrayList<Seat> seats = new ArrayList<>();
    private LocalDateTime departureDateTime;
    private BigDecimal price;
    private LocalDateTime arrivalDateTime;
    private FlightStatus status = FlightStatus.SCHEDULED;

    public Flight(String flightNumber, String departureCity, String arrivalCity,
            int totalSeats, LocalDateTime departureDateTime, BigDecimal price,
            LocalDateTime arrivalDateTime) {

        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Номер рейса не должно быть пустым!");
        }
        if (departureCity == null || departureCity.isBlank()) {
            throw new IllegalArgumentException("Город отправки не должно быть пустым!");
        }
        if (arrivalCity == null || arrivalCity.isBlank()) {
            throw new IllegalArgumentException("Город прибытия не должно быть пустым!");
        }
        if (departureCity.strip().equalsIgnoreCase(arrivalCity.strip())) {
            throw new IllegalArgumentException("Город отправки не должно совпадать с городом прибытия!");
        }
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Количетсво мест должно быть больше нуля!");
        }
        if (departureDateTime == null) {
            throw new IllegalArgumentException("Дата и время отправления не должно быть пустым!");
        }
        if (arrivalDateTime == null) {
            throw new IllegalArgumentException(
                    "Дата и время прибытия должны быть указаны.");
        }

        if (!arrivalDateTime.isAfter(departureDateTime)) {
            throw new IllegalArgumentException(
                    "Прибытие должно быть позже отправления.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0 || price.scale() > 2) {
            throw new IllegalArgumentException("Укажите положительную цену с не более чем двумя знаками после точки.");
        }

        for (int number = 1; number <= totalSeats; number++) {
            seats.add(new Seat(number));
        }

        this.flightNumber = flightNumber.strip();
        this.departureCity = departureCity.strip();
        this.arrivalCity = arrivalCity.strip();
        this.totalSeats = totalSeats;
        this.departureDateTime = departureDateTime;
        this.price = price.setScale(2);
        this.arrivalDateTime = arrivalDateTime;
    }

    @Override
    public String toString() {
        return "Рейс: " + flightNumber
                + ": " + departureCity
                + " -> " + arrivalCity
                + ", мест: " + totalSeats
                + ", вылет: " + departureDateTime
                + ", прибытие: " + arrivalDateTime
                + ", длительность: " + getDuration().toHours() + " ч "
                + getDuration().toMinutesPart() + " мин" // - оставшиеся минуты
                + ", Цена: " + price + " KZT"
                + ", статус: " + status;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getDepartureCity() {
        return departureCity;
    }

    public String getArrivalCity() {
        return arrivalCity;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public LocalDateTime getDepartureTime() {
        return departureDateTime;
    }

    public LocalDateTime getArrivalTime(){
        return arrivalDateTime;
    }

    public Duration getDuration(){
        return Duration.between(departureDateTime, arrivalDateTime); //промежуток между отправлением и прибытием
    }

    public BigDecimal getPrice() {
        return price;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public Seat findSeatByNumber(int number) {
        for (Seat seat : seats) {
            if (seat.getNumber() == number) {
                return seat;
            }

        }
        return null;
    }

    public ArrayList<Seat> findAvailableSeats() {
        ArrayList<Seat> availableSeats = new ArrayList<>();
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                availableSeats.add(seat);
            }
        }

        return availableSeats;
    }

    public void cancel(){
        if(status == FlightStatus.CANCELLED){
            throw new IllegalStateException("Рейс уже отменен");
        }
        status = FlightStatus.CANCELLED;
    }
}
