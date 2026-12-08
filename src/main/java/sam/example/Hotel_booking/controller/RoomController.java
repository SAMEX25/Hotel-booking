package sam.example.Hotel_booking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sam.example.Hotel_booking.dto.RoomRequest;
import sam.example.Hotel_booking.dto.RoomResponse;
import sam.example.Hotel_booking.service.RoomService;

import java.util.List;

@RestController
@RequestMapping("/api/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse addRoom(@PathVariable Long hotelId,
                                @Valid @RequestBody RoomRequest request) {
        return roomService.addRoom(hotelId, request);
    }

    @GetMapping
    public List<RoomResponse> getRooms(@PathVariable Long hotelId) {
        return roomService.getRooms(hotelId);
    }
}
