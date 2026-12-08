package sam.example.Hotel_booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sam.example.Hotel_booking.dto.BookingRequest;
import sam.example.Hotel_booking.dto.BookingResponse;
import sam.example.Hotel_booking.entity.Booking;
import sam.example.Hotel_booking.entity.BookingStatus;
import sam.example.Hotel_booking.entity.Room;
import sam.example.Hotel_booking.exception.BookingConflictException;
import sam.example.Hotel_booking.exception.InvalidBookingException;
import sam.example.Hotel_booking.exception.ResourceNotFoundException;
import sam.example.Hotel_booking.repository.BookingRepository;
import sam.example.Hotel_booking.repository.RoomRepository;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    @Transactional
    public BookingResponse create(BookingRequest req) {
        if (!req.checkOut().isAfter(req.checkIn())) {
            throw new InvalidBookingException("Check-out must be after check-in");
        }

        Room room = roomRepository.findById(req.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + req.roomId()));

        boolean taken = bookingRepository.existsOverlapping(
                room.getId(), req.checkIn(), req.checkOut(), BookingStatus.CONFIRMED);
        if (taken) {
            throw new BookingConflictException("Room is not available for the selected dates");
        }

        long nights = ChronoUnit.DAYS.between(req.checkIn(), req.checkOut());
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .room(room)
                .guestName(req.guestName())
                .guestEmail(req.guestEmail())
                .checkIn(req.checkIn())
                .checkOut(req.checkOut())
                .totalPrice(total)
                .status(BookingStatus.CONFIRMED)
                .build();

        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getByEmail(String email) {
        return bookingRepository.findByGuestEmailIgnoreCase(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = findOrThrow(id);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Booking is already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }

    private Booking findOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getRoom().getRoomNumber(),
                b.getGuestName(), b.getGuestEmail(), b.getCheckIn(), b.getCheckOut(),
                b.getTotalPrice(), b.getStatus());
    }
}