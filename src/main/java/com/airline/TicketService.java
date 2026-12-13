package com.airline;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;

public class TicketService {
    public Ticket buyTicket(String ticketNumber, 
                            Flight flight, 
                            Passenger passenger, 
                            int seatNumber){
        if(flight == null){
            throw new IllegalArgumentException("Рейс не должен быть пустым");
        }
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Покупка невозможна: рейс отменён.");
        }
        if(!flight.getDepartureTime().isAfter(LocalDateTime.now())){
            throw new IllegalStateException("Продажа билетов закрыта: время вылета наступило!");
        }
        Seat seat = flight.findSeatByNumber(seatNumber);
        if(seat == null){
            throw new IllegalArgumentException("Место не найдено!");
        }
        Ticket ticket = new Ticket(ticketNumber, flight, passenger, seat);
        seat.book();

        return ticket;
    }

    public BigDecimal calculateActiveTicketsTotal(ArrayList<Ticket> tickets){
        return tickets.stream().filter(ticket -> ticket.getStatus() == TicketStatus.ACTIVE)
                                .map(ticket -> ticket.getPriceAtPurchase())
                                .reduce(BigDecimal.ZERO, (sum, price) -> sum.add(price));
                                /*Накапливает общую сумму:
                                  - BigDecimal.ZERO — начальное значение.
                                  - sum — накопленная сумма.
                                  - price — очередная цена.
                                  - sum.add(price) возвращает новую сумму. */
    }
    
}
