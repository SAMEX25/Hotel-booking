package sam.example.Hotel_booking.dto;

import sam.example.Hotel_booking.entity.RoomType;

import java.math.BigDecimal;

public record RoomResponse(
        Long id,
        String roomNumber,
        RoomType type,
        BigDecimal pricePerNight,
        int capacity,
        Long hotelId) {
}