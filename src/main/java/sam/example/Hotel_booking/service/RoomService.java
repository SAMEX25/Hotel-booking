package sam.example.Hotel_booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sam.example.Hotel_booking.dto.RoomRequest;
import sam.example.Hotel_booking.dto.RoomResponse;
import sam.example.Hotel_booking.entity.Hotel;
import sam.example.Hotel_booking.entity.Room;
import sam.example.Hotel_booking.exception.ResourceNotFoundException;
import sam.example.Hotel_booking.repository.HotelRepository;
import sam.example.Hotel_booking.repository.RoomRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public RoomResponse addRoom(Long hotelId, RoomRequest req) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found: " + hotelId));

        Room room = Room.builder()
                .roomNumber(req.roomNumber())
                .type(req.type())
                .pricePerNight(req.pricePerNight())
                .capacity(req.capacity())
                .hotel(hotel)
                .build();

        return toResponse(roomRepository.save(room));
    }

    public List<RoomResponse> getRooms(Long hotelId) {
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel not found: " + hotelId);
        }
        return roomRepository.findByHotelId(hotelId).stream()
                .map(this::toResponse)
                .toList();
    }

    private RoomResponse toResponse(Room r) {
        return new RoomResponse(r.getId(), r.getRoomNumber(), r.getType(),
                r.getPricePerNight(), r.getCapacity(), r.getHotel().getId());
    }
}