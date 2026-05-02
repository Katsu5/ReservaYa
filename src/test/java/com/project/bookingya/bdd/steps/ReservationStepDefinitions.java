package com.project.bookingya.bdd.steps;

import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.project.bookingya.dtos.ReservationDto;
import com.project.bookingya.entities.GuestEntity;
import com.project.bookingya.entities.RoomEntity;
import com.project.bookingya.entities.ReservationEntity;
import com.project.bookingya.repositories.IGuestRepository;
import com.project.bookingya.repositories.IReservationRepository;
import com.project.bookingya.repositories.IRoomRepository;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;
import net.serenitybdd.screenplay.rest.interactions.Post;
import net.serenitybdd.screenplay.rest.interactions.Get;
import net.serenitybdd.screenplay.rest.interactions.Put;
import net.serenitybdd.screenplay.rest.interactions.Delete;
import net.serenitybdd.rest.SerenityRest;
import io.restassured.http.ContentType;
import static net.serenitybdd.screenplay.rest.questions.ResponseConsequence.seeThatResponse;
import static org.hamcrest.Matchers.*;

public class ReservationStepDefinitions {

    @LocalServerPort
    private int port;

    @Autowired
    private IGuestRepository guestRepository;

    @Autowired
    private IRoomRepository roomRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    private GuestEntity testGuest;
    private RoomEntity testRoom;
    private UUID savedReservationId;

    private final LocalDateTime checkIn = LocalDateTime.now().plusDays(1);
    private final LocalDateTime checkOut = LocalDateTime.now().plusDays(3);

    private Actor theGuest;

    @Before
    public void setTheStage() {
        theGuest = Actor.named("El Huésped");
        theGuest.whoCan(CallAnApi.at("http://localhost:" + port));
    }

    @After
    public void cleanUp() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
        guestRepository.deleteAll();
    }

    // ─────────────────────────────────────────────
    // BACKGROUND — precondiciones compartidas (Arrange Directo BD)
    // ─────────────────────────────────────────────

    @Given("que existe un huésped con identificación {string} y email {string}")
    public void queExisteUnHuésped(String identification, String email) {
        testGuest = new GuestEntity();
        testGuest.setName("Juan Pérez");
        testGuest.setIdentification(identification);
        testGuest.setEmail(email);
        @SuppressWarnings("null")
        GuestEntity savedGuest = guestRepository.save(testGuest);
        testGuest = savedGuest;
    }

    @And("que existe una habitación con código {string}")
    public void queExisteUnaHabitación(String code) {
        testRoom = new RoomEntity();
        testRoom.setCode(code);
        testRoom.setName("Habitación BDD");
        testRoom.setCity("Bogotá");
        testRoom.setNightlyPrice(new java.math.BigDecimal("150.00"));
        testRoom.setMaxGuests(2);
        testRoom.setAvailable(true);
        testRoom = roomRepository.save(testRoom);
    }

    // ─────────────────────────────────────────────
    // TEST 1: CREATE
    // ─────────────────────────────────────────────

    @When("el huésped crea una reserva para los próximos 1 a 3 días con {int} huéspedes y nota {string}")
    public void elHuéspedCreaUnaReserva(int guestsCount, String notes) {
        ReservationDto dto = new ReservationDto();
        dto.setGuestId(testGuest.getId());
        dto.setRoomId(testRoom.getId());
        dto.setCheckIn(checkIn);
        dto.setCheckOut(checkOut);
        dto.setGuestsCount(guestsCount);
        dto.setNotes(notes);

        theGuest.attemptsTo(
                Post.to("/reservation")
                        .with(request -> request.contentType(ContentType.JSON).body(dto)));
    }

    @Then("la reserva debe ser creada exitosamente")
    public void laReservaDebeSerCreadaExitosamente() {
        theGuest.should(
                seeThatResponse("La reserva se creó con éxito 200 OK",
                        response -> response.statusCode(200)
                                .body("id", notNullValue())
                                .body("guestId", equalTo(testGuest.getId().toString()))
                                .body("roomId", equalTo(testRoom.getId().toString()))));
    }

    // ─────────────────────────────────────────────
    // TEST 2: READ por ID
    // ─────────────────────────────────────────────

    @Given("que existe una reserva guardada con {int} huésped y nota {string}")
    public void queExisteUnaReservaGuardada(int guestsCount, String notes) {
        ReservationEntity entity = new ReservationEntity();
        entity.setGuestId(testGuest.getId());
        entity.setRoomId(testRoom.getId());
        entity.setCheckIn(checkIn);
        entity.setCheckOut(checkOut);
        entity.setGuestsCount(guestsCount);
        entity.setNotes(notes);
        ReservationEntity saved = reservationRepository.save(entity);
        savedReservationId = saved.getId();
    }

    @When("se busca la reserva por su ID")
    public void seBuscaLaReservaPorSuId() {
        theGuest.attemptsTo(
                Get.resource("/reservation/" + savedReservationId.toString()));
    }

    @Then("la reserva debe ser encontrada exitosamente")
    public void laReservaDebeSerEncontradaExitosamente() {
        theGuest.should(
                seeThatResponse("La reserva fue encontrada con éxito 200 OK",
                        response -> response.statusCode(200)
                                .body("id", equalTo(savedReservationId.toString()))));
    }

    // ─────────────────────────────────────────────
    // TEST 3: UPDATE
    // ─────────────────────────────────────────────

    @When("se actualiza la reserva con {int} huéspedes y nota {string}")
    public void seActualizaLaReserva(int guestsCount, String notes) {
        ReservationDto updateDto = new ReservationDto();
        updateDto.setGuestId(testGuest.getId());
        updateDto.setRoomId(testRoom.getId());
        updateDto.setCheckIn(checkIn.plusHours(1));
        updateDto.setCheckOut(checkOut.plusHours(1));
        updateDto.setGuestsCount(guestsCount);
        updateDto.setNotes(notes);

        theGuest.attemptsTo(
                Put.to("/reservation/" + savedReservationId.toString())
                        .with(request -> request.contentType(ContentType.JSON).body(updateDto)));
    }

    @Then("la reserva debe ser actualizada exitosamente")
    public void laReservaDebeSerActualizadaExitosamente() {
        theGuest.should(
                seeThatResponse("La reserva fue actualizada con éxito 200 OK",
                        response -> response.statusCode(200)
                                .body("id", equalTo(savedReservationId.toString()))));
    }

    // ─────────────────────────────────────────────
    // TEST 4: DELETE
    // ─────────────────────────────────────────────

    @When("se elimina la reserva")
    public void seEliminaLaReserva() {
        theGuest.attemptsTo(
                Delete.from("/reservation/" + savedReservationId.toString()));
    }

    @Then("la reserva ya no debe existir en el sistema")
    public void laReservaYaNoPuedeExistirEnElSistema() {
        theGuest.should(
                seeThatResponse("La reserva fue eliminada con éxito 200 OK",
                        response -> response.statusCode(200)));
        assertFalse(reservationRepository.findById(savedReservationId).isPresent(),
                "La reserva no debe existir en BD después de eliminar");
    }

    // ─────────────────────────────────────────────
    // TEST 5: GET ALL
    // ─────────────────────────────────────────────

    @Given("que existen {int} reservas creadas en el sistema")
    public void queExistenReservasCreadasEnElSistema(int count) {
        for (int i = 0; i < count; i++) {
            ReservationEntity entity = new ReservationEntity();
            entity.setGuestId(testGuest.getId());
            entity.setRoomId(testRoom.getId());
            entity.setCheckIn(checkIn.plusDays(i * 4L));
            entity.setCheckOut(checkOut.plusDays(i * 4L));
            entity.setGuestsCount(1);
            reservationRepository.save(entity);
        }
    }

    @When("se consultan todas las reservas")
    public void seConsultanTodasLasReservas() {
        theGuest.attemptsTo(
                Get.resource("/reservation"));
    }

    @Then("el sistema debe retornar exactamente {int} reservas")
    public void elSistemaDebeRetornarExactamenteReservas(int expected) {
        theGuest.should(
                seeThatResponse("Se retornan las reservas esperadas",
                        response -> response.statusCode(200)
                                .body("size()", equalTo(expected))));
    }

    // ─────────────────────────────────────────────
    // TEST 6: GET BY GUEST ID
    // ─────────────────────────────────────────────

    @Given("que existen {int} reservas para el mismo huésped")
    public void queExistenReservasParaElMismoHuésped(int count) {
        queExistenReservasCreadasEnElSistema(count);
    }

    @When("se consultan las reservas del huésped")
    public void seConsultanLasReservasDelHuésped() {
        theGuest.attemptsTo(
                Get.resource("/reservation/guest/" + testGuest.getId().toString()));
    }

    @Then("el sistema debe retornar exactamente {int} reservas del huésped")
    public void elSistemaDebeRetornarReservasDelHuésped(int expected) {
        elSistemaDebeRetornarExactamenteReservas(expected);
    }

    @And("todas las reservas deben pertenecer al mismo huésped")
    public void todasLasReservasDebenPertenecerAlMismoHuésped() {
        theGuest.should(
                seeThatResponse("Todas las reservas son del huésped",
                        response -> response.body("guestId", everyItem(equalTo(testGuest.getId().toString())))));
    }

    // ─────────────────────────────────────────────
    // TEST 7: GET BY ROOM ID
    // ─────────────────────────────────────────────

    @Given("que existen {int} reservas para la misma habitación")
    public void queExistenReservasParaLaMismaHabitación(int count) {
        queExistenReservasCreadasEnElSistema(count);
    }

    @When("se consultan las reservas de la habitación")
    public void seConsultanLasReservasDeLaHabitación() {
        theGuest.attemptsTo(
                Get.resource("/reservation/room/" + testRoom.getId().toString()));
    }

    @Then("el sistema debe retornar exactamente {int} reservas de la habitación")
    public void elSistemaDebeRetornarReservasDeLaHabitación(int expected) {
        elSistemaDebeRetornarExactamenteReservas(expected);
    }

    @And("todas las reservas deben pertenecer a la misma habitación")
    public void todasLasReservasDebenPertenecerALaMismaHabitación() {
        theGuest.should(
                seeThatResponse("Todas las reservas son de la habitación",
                        response -> response.body("roomId", everyItem(equalTo(testRoom.getId().toString())))));
    }

    // ─────────────────────────────────────────────
    // TEST 8 & 9: IS ROOM AVAILABLE
    // ─────────────────────────────────────────────

    @Given("que existe una reserva para la habitación del día {int} al día {int}")
    public void queExisteUnaReservaParaLaHabitación(int fromDay, int toDay) {
        ReservationEntity entity = new ReservationEntity();
        entity.setGuestId(testGuest.getId());
        entity.setRoomId(testRoom.getId());
        entity.setCheckIn(LocalDateTime.now().plusDays(fromDay));
        entity.setCheckOut(LocalDateTime.now().plusDays(toDay));
        entity.setGuestsCount(1);
        reservationRepository.save(entity);
    }

    @When("se verifica disponibilidad de la habitación a partir del día {int}")
    public void seVerificaDisponibilidadDeLaHabitación(int fromDay) {
        LocalDateTime availableCheckIn = LocalDateTime.now().plusDays(fromDay);
        LocalDateTime availableCheckOut = availableCheckIn.plusDays(2);

        theGuest.attemptsTo(
                Get.resource("/reservation/availability/room/" + testRoom.getId().toString()
                        + "?checkIn=" + availableCheckIn.toString()
                        + "&checkOut=" + availableCheckOut.toString()));
    }

    @Then("la habitación debe estar disponible en esas fechas")
    public void laHabitaciónDebeEstarDisponibleEnEsasFechas() {
        theGuest.should(
                seeThatResponse("La habitación está disponible",
                        response -> response.statusCode(200)
                                .body("available", equalTo(true))));
    }

    @When("se verifica disponibilidad de la habitación en las mismas fechas")
    public void seVerificaDisponibilidadDeLaHabitacionEnLasMismasFechas() {
        LocalDateTime checkInL = LocalDateTime.now().plusDays(1);
        LocalDateTime checkOutL = LocalDateTime.now().plusDays(3);

        theGuest.attemptsTo(
                Get.resource("/reservation/availability/room/" + testRoom.getId().toString()
                        + "?checkIn=" + checkInL.toString()
                        + "&checkOut=" + checkOutL.toString()));
    }

    @Then("la habitación NO debe estar disponible")
    public void laHabitacionNoDebeEstarDisponible() {
        theGuest.should(
                seeThatResponse("La habitación no está disponible",
                        response -> response.statusCode(200)
                                .body("available", equalTo(false))));
    }

    // ─────────────────────────────────────────────
    // PASOS COMPARTIDOS (usados en varios tests)
    // ─────────────────────────────────────────────

    @And("la reserva debe tener {int} huéspedes")
    public void laReservaDebeTenerHuéspedes(int expected) {
        theGuest.should(
                seeThatResponse("La reserva tiene " + expected + " huéspedes",
                        response -> response.body("guestsCount", equalTo(expected))));
    }

    @And("la reserva debe tener la nota {string}")
    public void laReservaDebeTenerLaNota(String expected) {
        theGuest.should(
                seeThatResponse("La reserva tiene la nota correcta",
                        response -> response.body("notes", equalTo(expected))));
    }
}
