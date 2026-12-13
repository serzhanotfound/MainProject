package com.airline;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FlightService {
    public Flight createFlight(
            String flightNumber,
            String departureCity,
            String arrivalCity,
            int totalSeats,
            LocalDateTime departureDateTime,
            BigDecimal price,
            LocalDateTime arrivalDateTime) {
        if (departureDateTime == null) {
            throw new IllegalArgumentException(
                    "Дата и время отправления должны быть указаны!");
        }

        if (!departureDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Дата и время вылета должны быть в будущем!");
        }

        return new Flight(
                flightNumber, departureCity, arrivalCity,
                totalSeats, departureDateTime, price, arrivalDateTime);
    }

    public static Flight findFlightByNumber(ArrayList<Flight> flights, String flightNumber) {
        return SearchUtils.findByNumber(flights, flightNumber, flight -> flight.getFlightNumber());
    }

    public int cancelFlight(Flight flight, ArrayList<Ticket> tickets){
        if(flight == null){
            throw new IllegalArgumentException("Рейс не найден");
        }
        if(tickets == null){
            throw new IllegalArgumentException("Список билетов не указан");
        }
        if(flight.getStatus() == FlightStatus.CANCELLED){
            throw new IllegalStateException("Рейс уже отменен");
        }
        if(!flight.getDepartureTime().isAfter(LocalDateTime.now())){
            throw new IllegalStateException("Время вылета уже наступило"); 
        }
        int cancelledTickets = 0;
        for(Ticket ticket : tickets){
            if(ticket.getFlight() == flight && ticket.getStatus() == TicketStatus.ACTIVE){
                ticket.cancel();
                cancelledTickets++;
            }
        }
        flight.cancel();
        return cancelledTickets;
        
    }

    public List<Flight> findFlightsForSale(ArrayList<Flight> flights){
        LocalDateTime now = LocalDateTime.now();

        return flights.stream().filter(flight -> flight.getStatus() == FlightStatus.SCHEDULED)
                                .filter(flight -> flight.getDepartureTime().isAfter(now))
                                .filter(flight -> !flight.findAvailableSeats().isEmpty())
                                .toList();
                                /*1. stream() начинает обработку рейсов из списка.
                                2. Первый filter() оставляет запланированные рейсы.
                                3. Второй оставляет рейсы с будущим временем вылета.
                                4. Третий оставляет рейсы, имеющие свободные места.
                                5. toList() собирает прошедшие проверки объекты в результирующий список.*/
    }

    public Map<String, Long> countFlightsByDestination(List<Flight> flights){
        return flights.stream().collect(Collectors.groupingBy(flight -> 
                                                                    flight.getArrivalCity(), Collectors.counting()));
            /*- Map<String, Long> хранит пары город → количество. Город имеет тип String, количество — Long.
              - groupingBy() объединяет рейсы с одинаковым городом прибытия.
              - counting() считает рейсы внутри каждой группы.
              - collect() собирает результат обработки в Map.
              Тип Long здесь используется потому, что Collectors.counting() возвращает количество именно этого типа. */
    }

}