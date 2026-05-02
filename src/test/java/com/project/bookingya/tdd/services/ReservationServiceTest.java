package com.project.bookingya.tdd.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.project.bookingya.dtos.ReservationDto;
import com.project.bookingya.entities.GuestEntity;
import com.project.bookingya.entities.ReservationEntity;
import com.project.bookingya.entities.RoomEntity;
import com.project.bookingya.models.Reservation;
import com.project.bookingya.repositories.IGuestRepository;
import com.project.bookingya.repositories.IReservationRepository;
import com.project.bookingya.repositories.IRoomRepository;
import com.project.bookingya.services.ReservationService;
import com.project.bookingya.shared.config.ModelMapperConfig;

/**
 * Pruebas TDD para ReservationService
 * 
 * @DataJpaTest: Solo carga la configuración JPA/BD. No carga toda la app.
 *               TestEntityManager: Permite insertar datos manualmente en las
 *               pruebas.
 *               H2 en memoria: Se configura automáticamente desde
 *               application-test.properties
 * 
 *               HAPPY PATH = Solo casos donde TODO funciona correctamente ✅
 */
@DataJpaTest
@Import(ModelMapperConfig.class) // Importa la configuración de ModelMapper
@ActiveProfiles("test") // Usa application-test.properties
@DisplayName("Pruebas TDD para ReservationService - Happy Path")
public class ReservationServiceTest {

    // ===== INYECCIONES =====
    @Autowired
    private TestEntityManager entityManager; // Para insertar datos de prueba

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IRoomRepository roomRepository;

    @Autowired
    private IGuestRepository guestRepository;

    // El servicio que vamos a probar
    private ReservationService reservationService;

    // ===== DATOS DE PRUEBA =====
    private GuestEntity testGuest;
    private RoomEntity testRoom;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;

    @Autowired
    private org.modelmapper.ModelMapper modelMapper;

    /**
     * Se ejecuta ANTES de cada prueba.
     * Aquí preparamos los datos que necesitan todas las pruebas.
     */
    @BeforeEach
    public void setUp() {
        // Crear el servicio con los repositorios reales (de BD H2)
        reservationService = new ReservationService(
                reservationRepository,
                roomRepository,
                guestRepository,
                modelMapper);

        // ===== CREAR DATOS DE PRUEBA =====

        // 1. Crear un huésped de prueba
        testGuest = com.project.bookingya.data.ReservationData.createTestGuest();
        entityManager.persistAndFlush(testGuest);

        // 2. Crear una habitación de prueba
        testRoom = com.project.bookingya.data.ReservationData.createTestRoom();
        entityManager.persistAndFlush(testRoom);

        // 3. Crear fechas de prueba
        checkIn = LocalDateTime.now().plusDays(1); // Mañana
        checkOut = LocalDateTime.now().plusDays(3); // Dentro de 3 días
    }

    // ===== PRUEBAS DE CRUD =====

    /**
     * TEST 1: CREATE - Crear una reserva válida
     * 
     * ARRANGE: Preparamos los datos (ya están en @BeforeEach)
     * ACT: Llamamos a create()
     * ASSERT: Verificamos que la reserva se guardó correctamente
     */
    @Test
    @DisplayName("✅ Crear una reserva válida")
    public void testCreateReservation_HappyPath() {
        // ARRANGE (Preparar datos)
        ReservationDto reservationDto = com.project.bookingya.data.ReservationData.createTestReservationDto(testGuest.getId(), testRoom.getId(), checkIn, checkOut);

        // ACT (Ejecutar)
        Reservation createdReservation = reservationService.create(reservationDto);

        // ASSERT (Verificar)
        assertNotNull(createdReservation.getId(), "El ID no debe ser nulo");
        assertEquals(testGuest.getId(), createdReservation.getGuestId(), "El guestId debe coincidir");
        assertEquals(testRoom.getId(), createdReservation.getRoomId(), "El roomId debe coincidir");
        assertEquals(2, createdReservation.getGuestsCount(), "Debe tener 2 huéspedes");
        assertEquals("Reserva de prueba", createdReservation.getNotes(), "Las notas deben coincidir");
    }

    /**
     * TEST 2: READ - Obtener una reserva por ID
     * 
     * ARRANGE: Crear una reserva primero
     * ACT: Obtenerla por ID
     * ASSERT: Verificar que los datos coinciden
     */
    @Test
    @DisplayName("✅ Obtener una reserva por ID")
    public void testGetReservationById_HappyPath() {
        // ARRANGE: Crear y guardar una reserva
        ReservationEntity reservation = new ReservationEntity();
        reservation.setGuestId(testGuest.getId());
        reservation.setRoomId(testRoom.getId());
        reservation.setCheckIn(checkIn);
        reservation.setCheckOut(checkOut);
        reservation.setGuestsCount(1);
        reservation.setNotes("Test retrieve");
        entityManager.persistAndFlush(reservation);

        // ACT: Obtener por ID
        Reservation retrieved = reservationService.getById(reservation.getId());

        // ASSERT: Verificar los datos
        assertNotNull(retrieved, "La reserva no debe ser nula");
        assertEquals(reservation.getId(), retrieved.getId(), "Los IDs deben coincidir");
        assertEquals(testGuest.getId(), retrieved.getGuestId(), "El guestId debe coincidir");
        assertEquals(1, retrieved.getGuestsCount(), "Debe tener 1 huésped");
    }

    /**
     * TEST 3: UPDATE - Actualizar una reserva
     * 
     * ARRANGE: Crear una reserva
     * ACT: Actualizarla con nuevos datos
     * ASSERT: Verificar que los datos se actualizaron
     */
    @Test
    @DisplayName("✅ Actualizar una reserva existente")
    public void testUpdateReservation_HappyPath() {
        // ARRANGE: Crear una reserva
        ReservationEntity reservation = new ReservationEntity();
        reservation.setGuestId(testGuest.getId());
        reservation.setRoomId(testRoom.getId());
        reservation.setCheckIn(checkIn);
        reservation.setCheckOut(checkOut);
        reservation.setGuestsCount(1);
        reservation.setNotes("Nota original");
        entityManager.persistAndFlush(reservation);
        UUID reservationId = reservation.getId();

        // ARRANGE: Preparar datos nuevos
        ReservationDto updateDto = new ReservationDto();
        updateDto.setGuestId(testGuest.getId());
        updateDto.setRoomId(testRoom.getId());
        updateDto.setCheckIn(checkIn.plusHours(1)); // Cambiar checkIn
        updateDto.setCheckOut(checkOut.plusHours(1)); // Cambiar checkOut
        updateDto.setGuestsCount(2); // Cambiar cantidad de huéspedes
        updateDto.setNotes("Nota actualizada"); // Cambiar nota

        // ACT: Actualizar
        Reservation updated = reservationService.update(updateDto, reservationId);

        // ASSERT: Verificar cambios
        assertEquals(reservationId, updated.getId(), "El ID debe ser el mismo");
        assertEquals(2, updated.getGuestsCount(), "La cantidad de huéspedes debe ser 2");
        assertEquals("Nota actualizada", updated.getNotes(), "La nota debe estar actualizada");
    }

    /**
     * TEST 4: DELETE - Eliminar una reserva
     * 
     * ARRANGE: Crear una reserva
     * ACT: Eliminarla
     * ASSERT: Verificar que ya no existe
     */
    @Test
    @DisplayName("✅ Eliminar una reserva existente")
    @SuppressWarnings("null")
    public void testDeleteReservation_HappyPath() {
        // ARRANGE: Crear una reserva
        ReservationEntity reservation = new ReservationEntity();
        reservation.setGuestId(testGuest.getId());
        reservation.setRoomId(testRoom.getId());
        reservation.setCheckIn(checkIn);
        reservation.setCheckOut(checkOut);
        reservation.setGuestsCount(1);
        entityManager.persistAndFlush(reservation);
        UUID reservationId = reservation.getId();

        // VERIFICAR que existe ANTES de eliminar
        Optional<ReservationEntity> beforeDelete = reservationRepository.findById(reservationId);
        assertTrue(beforeDelete.isPresent(), "La reserva debe existir antes de eliminar");

        // ACT: Eliminar
        reservationService.delete(reservationId);

        // ASSERT: Verificar que ya no existe
        Optional<ReservationEntity> afterDelete = reservationRepository.findById(reservationId);
        assertFalse(afterDelete.isPresent(), "La reserva no debe existir después de eliminar");
    }

    /**
     * TEST 5: GET ALL - Obtener todas las reservas
     * 
     * ARRANGE: Crear varias reservas
     * ACT: Obtener todas
     * ASSERT: Verificar cantidad y datos
     */
    @Test
    @DisplayName("✅ Obtener todas las reservas")
    public void testGetAllReservations_HappyPath() {
        // ARRANGE: Crear 3 reservas
        for (int i = 0; i < 3; i++) {
            ReservationEntity reservation = new ReservationEntity();
            reservation.setGuestId(testGuest.getId());
            reservation.setRoomId(testRoom.getId());
            reservation.setCheckIn(checkIn.plusDays(i));
            reservation.setCheckOut(checkOut.plusDays(i));
            reservation.setGuestsCount(1);
            entityManager.persistAndFlush(reservation);
        }

        // ACT: Obtener todas
        List<Reservation> reservations = reservationService.getAll();

        // ASSERT: Verificar cantidad
        assertEquals(3, reservations.size(), "Debe haber 3 reservas");
        assertFalse(reservations.isEmpty(), "La lista no debe estar vacía");
    }

    /**
     * TEST 6: GET BY GUEST ID - Obtener reservas de un huésped específico
     * 
     * ARRANGE: Crear reservas para diferentes huéspedes
     * ACT: Obtener reservas de un huésped específico
     * ASSERT: Verificar que retorna las correctas
     */
    @Test
    @DisplayName("✅ Obtener reservas por ID de huésped")
    public void testGetReservationsByGuestId_HappyPath() {
        // ARRANGE: Crear 2 reservas para el mismo huésped
        for (int i = 0; i < 2; i++) {
            ReservationEntity reservation = new ReservationEntity();
            reservation.setGuestId(testGuest.getId());
            reservation.setRoomId(testRoom.getId());
            reservation.setCheckIn(checkIn.plusDays(i));
            reservation.setCheckOut(checkOut.plusDays(i));
            reservation.setGuestsCount(1);
            entityManager.persistAndFlush(reservation);
        }

        // ACT: Obtener por guestId
        List<Reservation> reservations = reservationService.getByGuestId(testGuest.getId());

        // ASSERT: Verificar
        assertEquals(2, reservations.size(), "Debe haber 2 reservas para este huésped");
        assertTrue(
                reservations.stream().allMatch(r -> r.getGuestId().equals(testGuest.getId())),
                "Todas las reservas deben pertenecer al huésped");
    }

    /**
     * TEST 7: GET BY ROOM ID - Obtener reservas de una habitación específica
     * 
     * ARRANGE: Crear reservas para la misma habitación
     * ACT: Obtener reservas de la habitación
     * ASSERT: Verificar que retorna las correctas
     */
    @Test
    @DisplayName("✅ Obtener reservas por ID de habitación")
    public void testGetReservationsByRoomId_HappyPath() {
        // ARRANGE: Crear 2 reservas para la misma habitación
        for (int i = 0; i < 2; i++) {
            ReservationEntity reservation = new ReservationEntity();
            reservation.setGuestId(testGuest.getId());
            reservation.setRoomId(testRoom.getId());
            reservation.setCheckIn(checkIn.plusDays(i));
            reservation.setCheckOut(checkOut.plusDays(i));
            reservation.setGuestsCount(1);
            entityManager.persistAndFlush(reservation);
        }

        // ACT: Obtener por roomId
        List<Reservation> reservations = reservationService.getByRoomId(testRoom.getId());

        // ASSERT: Verificar
        assertEquals(2, reservations.size(), "Debe haber 2 reservas para esta habitación");
        assertTrue(
                reservations.stream().allMatch(r -> r.getRoomId().equals(testRoom.getId())),
                "Todas las reservas deben pertenecer a la habitación");
    }

    /**
     * TEST 8: IS ROOM AVAILABLE - Verificar disponibilidad de habitación
     * 
     * ARRANGE: Crear una reserva
     * ACT: Verificar si la habitación está disponible en otras fechas
     * ASSERT: Debe estar disponible en fechas sin conflicto
     */
    @Test
    @DisplayName("✅ Verificar disponibilidad de habitación")
    public void testIsRoomAvailable_HappyPath() {
        // ARRANGE: Crear una reserva del 2 al 5 de junio
        ReservationEntity reservation = new ReservationEntity();
        reservation.setGuestId(testGuest.getId());
        reservation.setRoomId(testRoom.getId());
        reservation.setCheckIn(checkIn);
        reservation.setCheckOut(checkOut);
        reservation.setGuestsCount(1);
        entityManager.persistAndFlush(reservation);

        // ACT & ASSERT: Verificar que está DISPONIBLE en otras fechas
        LocalDateTime availableCheckIn = checkOut.plusDays(1); // Después de checkOut
        LocalDateTime availableCheckOut = availableCheckIn.plusDays(2);

        boolean isAvailable = reservationService.isRoomAvailable(
                testRoom.getId(),
                availableCheckIn,
                availableCheckOut);

        assertTrue(isAvailable, "La habitación debe estar disponible en fechas sin conflicto");
    }
}
