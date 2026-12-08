package sam.example.Hotel_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sam.example.Hotel_booking.entity.Room;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelId(Long hotelId);
}