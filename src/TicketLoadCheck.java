import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketLoadCheck {
    public static void main(String[] args) throws IOException{

        //===== Проверочный запук функций TicketStorage.save() && TicketStorage.load() =====
        
        ArrayList<Flight> flights = new ArrayList<>();

        Flight flight = new Flight( "CHECK101", "Алматы", "Астана", 2,
                LocalDateTime.now().plusDays(1),
                new BigDecimal("25000.00"));
        flights.add(flight);

        Path file = Files.createTempFile("tickets-check-", ".txt");

        Files.write(file, List.of(
            "T1", "CHECK101", "1",
                "Алия", "Омарова", "25000.00", "CANCELLED",

                "T2", "CHECK101", "1",
                "Марат", "Асанов", "25000.00", "CANCELLED"
        ), StandardCharsets.UTF_8);
        
        try{
            ArrayList<Ticket> tickets = TicketStorage.load(file, flights);
            System.out.println("Загружено билетов: " + tickets.size());
        } catch(IllegalArgumentException e){
            System.out.println("Загрузка отклонена: " + e.getMessage());
        }

        System.out.println("После загрузки: " + flight.findSeatByNumber(1));
        System.out.println("Тестовый файл: " + file.toAbsolutePath());
    }
}
