package sam.example.Hotel_booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sam.example.Hotel_booking.dto.HotelRequest;
import sam.example.Hotel_booking.dto.HotelResponse;
import sam.example.Hotel_booking.entity.Hotel;
import sam.example.Hotel_booking.exception.ResourceNotFoundException;
import sam.example.Hotel_booking.repository.HotelRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelResponse create(HotelRequest req) {
        Hotel hotel = Hotel.builder()
                .name(req.name())
                .city(req.city())
                .address(req.address())
                .description(req.description())
                .build();
        return toResponse(hotelRepository.save(hotel));
    }

    public List<HotelResponse> getAll(String city) {
        List<Hotel> hotels = (city == null)
                ? hotelRepository.findAll()
                : hotelRepository.findByCityIgnoreCase(city);
        return hotels.stream().map(this::toResponse).toList();
    }

    public HotelResponse getById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found: " + id));
        return toResponse(hotel);
    }

    private HotelResponse toResponse(Hotel h) {
        return new HotelResponse(h.getId(), h.getName(), h.getCity(),
                h.getAddress(), h.getDescription());
    }
}