package com.project.bookingya.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.bookingya.entities.GuestEntity;
import com.project.bookingya.entities.RoomEntity;
import com.project.bookingya.dtos.ReservationDto;

/**
 * Utility class to provide test data for reservations.
 */
public class ReservationData {

    public static GuestEntity createTestGuest() {
        GuestEntity guest = new GuestEntity();
        guest.setName("Juan Pérez");
        guest.setEmail("juan@example.com");
        guest.setIdentification("12345678");
        return guest;
    }

    public static RoomEntity createTestRoom() {
        RoomEntity room = new RoomEntity();
        room.setCode("ROOM-001");
        room.setName("Habitación doble confortable");
        room.setCity("Bogotá");
        room.setNightlyPrice(new BigDecimal("150.00"));
        room.setMaxGuests(2);
        room.setAvailable(true);
        return room;
    }

    public static ReservationDto createTestReservationDto(java.util.UUID guestId, java.util.UUID roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        ReservationDto dto = new ReservationDto();
        dto.setGuestId(guestId);
        dto.setRoomId(roomId);
        dto.setCheckIn(checkIn);
        dto.setCheckOut(checkOut);
        dto.setGuestsCount(2);
        dto.setNotes("Reserva de prueba");
        return dto;
    }
}
