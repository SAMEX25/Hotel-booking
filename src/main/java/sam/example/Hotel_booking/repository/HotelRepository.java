package sam.example.Hotel_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sam.example.Hotel_booking.entity.Hotel;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByCityIgnoreCase(String city);
}