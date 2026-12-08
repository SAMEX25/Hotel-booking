package sam.example.Hotel_booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import sam.example.Hotel_booking.entity.RoomType;

import java.math.BigDecimal;

public record RoomRequest(
        @NotBlank String roomNumber,
        @NotNull RoomType type,
        @NotNull @Positive BigDecimal pricePerNight,
        @Min(1) int capacity) {
}
