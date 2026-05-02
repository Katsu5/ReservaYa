import { test, expect } from '@playwright/test';
import { ReservationPage } from '../pages/ReservationPage';

// ─────────────────────────────────────────────────────────────────────────────
//  CRITERIOS DE ACEPTACIÓN — BookingYa / Flujo de Reservas
// ─────────────────────────────────────────────────────────────────────────────
//
//  CA-001 — CREAR RESERVA (Happy Path)
//    Como usuario del sistema, quiero crear una reserva válida para un
//    huésped y una habitación, de modo que el sistema me retorne una
//    confirmación con el ID único de la reserva creada.
//
//  CA-002 — CONSULTAR RESERVA POR ID
//    Como usuario, quiero consultar una reserva por su ID, para que el
//    sistema me muestre sus datos exactos (huésped, habitación y fechas).
//
//  CA-003 — VERIFICAR DISPONIBILIDAD (Sad Path / Regla de negocio)
//    Como usuario, quiero verificar que una habitación ya reservada NO
//    esté disponible en esas mismas fechas, para evitar reservas duplicadas.
//
//  CA-004 — ACTUALIZAR RESERVA
//    Como usuario, quiero poder modificar los detalles de una reserva existente
//    (ej. cambiar fechas o número de huéspedes) para ajustarla a mis necesidades,
//    y que el sistema mantenga el mismo ID de reserva.
//
//  CA-005 — CONSULTAR RESERVAS POR HUÉSPED
//    Como usuario, quiero poder ver una lista de todas mis reservas actuales
//    e históricas asociadas a mi perfil, para llevar un control de mis viajes.
//
//  CA-006 — ELIMINAR RESERVA
//    Como usuario, quiero tener la posibilidad de cancelar/eliminar mi reserva
//    para liberar la habitación en caso de que mis planes cambien, asegurando
//    que la reserva ya no sea accesible en el sistema.
//
// ─────────────────────────────────────────────────────────────────────────────

test.describe('BookingYa — Flujo de Gestión de Reservas (ATDD)', () => {

  let reservationPage: ReservationPage;

  // IDs generados durante el setup (compartidos entre tests del bloque)
  let guestId: string;
  let roomId: string;

  // Fechas de prueba reutilizables
  const checkIn  = '2026-09-10T14:00:00';
  const checkOut = '2026-09-14T12:00:00';

  // ── SETUP: se ejecuta UNA VEZ antes del bloque describe ─────────────────
  // Se usan IDs con timestamp para garantizar unicidad en cada ejecución,
  // independientemente del estado de la DB H2 (que puede persistir si la app
  // sigue corriendo entre ejecuciones de los tests).
  test.beforeAll(async ({ playwright }) => {
    const request = await playwright.request.newContext({
      baseURL: 'http://localhost:8080',
      extraHTTPHeaders: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
    });
    reservationPage = new ReservationPage(request);

    // Timestamp único para este run — garantiza que no haya colisiones
    const runId = Date.now();

    // Arrange global: crear datos de apoyo únicos para esta ejecución
    guestId = await reservationPage.createGuest({
      name:           `Ana García ATDD-${runId}`,
      identification: `ATDD-${runId}`,
      email:          `ana.${runId}@bookingya.com`,
    });

    roomId = await reservationPage.createRoom({
      code:         `ATDD-ROOM-${runId}`,
      name:         'Suite ATDD',
      city:         'Medellín',
      nightlyPrice: 250.00,
      maxGuests:    3,
      available:    true,
    });

    console.log(`\n✅ Setup completado → guestId: ${guestId} | roomId: ${roomId}\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-001 — CREAR RESERVA (Happy Path)
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-001 | Debe crear una reserva válida y retornar confirmación con ID', async () => {
    // ── ARRANGE ─────────────────────────────────────────────────────────────
    const reservationData = {
      guestId,
      roomId,
      checkIn,
      checkOut,
      guestsCount: 2,
      notes: 'Reserva de prueba ATDD - Suite test',
    };

    // ── ACT ─────────────────────────────────────────────────────────────────
    const { status, body } = await reservationPage.createReservation(reservationData);

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(status, 'El sistema debe responder con HTTP 200 OK').toBe(200);
    expect(body.id, 'La respuesta debe incluir un ID único de reserva').toBeTruthy();
    expect(body.guestId, 'El ID del huésped debe coincidir con el enviado').toBe(guestId);
    expect(body.roomId, 'El ID de la habitación debe coincidir con el enviado').toBe(roomId);
    expect(body.guestsCount, 'La cantidad de huéspedes debe ser 2').toBe(2);
    expect(body.notes, 'Las notas deben coincidir con las enviadas').toBe(reservationData.notes);

    console.log(`\n✅ CA-001 PASS → Reserva creada con ID: ${body.id}\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-002 — CONSULTAR RESERVA POR ID
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-002 | Debe consultar una reserva por ID y retornar sus datos exactos', async () => {
    // ── ARRANGE: Crear la reserva que luego vamos a consultar ─────────────
    const { body: created } = await reservationPage.createReservation({
      guestId,
      roomId,
      checkIn:     '2026-10-01T14:00:00',
      checkOut:    '2026-10-05T12:00:00',
      guestsCount: 1,
      notes:       'Reserva para consulta — CA-002',
    });
    const reservationId = created.id;

    // ── ACT: Consultar por ID ─────────────────────────────────────────────
    const { status, body } = await reservationPage.getReservationById(reservationId);

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(status, 'Debe responder HTTP 200 OK al consultar una reserva existente').toBe(200);
    expect(body.id, 'El ID de la reserva retornada debe coincidir').toBe(reservationId);
    expect(body.guestId, 'El huésped debe coincidir').toBe(guestId);
    expect(body.roomId, 'La habitación debe coincidir').toBe(roomId);
    expect(body.notes, 'Las notas deben coincidir').toBe('Reserva para consulta — CA-002');

    console.log(`\n✅ CA-002 PASS → Reserva ${reservationId} consultada correctamente\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-003 — VERIFICAR DISPONIBILIDAD (Sad Path / Regla de Negocio)
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-003 | La habitación NO debe estar disponible si las fechas se cruzan', async () => {
    // ── ARRANGE: Crear una reserva que ocupa la habitación en esas fechas ──
    await reservationPage.createReservation({
      guestId,
      roomId,
      checkIn:     '2026-11-01T14:00:00',
      checkOut:    '2026-11-05T12:00:00',
      guestsCount: 2,
      notes:       'Reserva bloqueante para disponibilidad',
    });

    // ── ACT: Verificar disponibilidad en las mismas fechas ────────────────
    const { status, available } = await reservationPage.checkRoomAvailability(
      roomId,
      '2026-11-01T14:00:00',
      '2026-11-05T12:00:00',
    );

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(status, 'Debe responder HTTP 200 OK').toBe(200);
    expect(available, 'La habitación NO debe estar disponible en fechas ya reservadas').toBe(false);

    console.log(`\n✅ CA-003 PASS → El sistema detectó correctamente que la habitación NO está disponible\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-004 — ACTUALIZAR RESERVA
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-004 | Debe actualizar los datos de una reserva existente', async () => {
    // ── ARRANGE: Crear una reserva inicial ─────────────────────────────
    const { body: initial } = await reservationPage.createReservation({
      guestId,
      roomId,
      checkIn:     '2026-12-01T14:00:00',
      checkOut:    '2026-12-05T12:00:00',
      guestsCount: 2,
      notes:       'Notas originales',
    });

    const updatedData = {
      guestId,
      roomId,
      checkIn:     '2026-12-01T14:00:00',
      checkOut:    '2026-12-07T12:00:00', // Extendimos el check-out
      guestsCount: 3, // Añadimos un huésped
      notes:       'Notas actualizadas (ATDD CA-004)',
    };

    // ── ACT: Actualizar la reserva ─────────────────────────────────────────
    const { status, body } = await reservationPage.updateReservation(initial.id, updatedData);

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(status, 'Debe responder HTTP 200 OK al actualizar').toBe(200);
    expect(body.id, 'El ID de la reserva no debe cambiar').toBe(initial.id);
    expect(body.checkOut, 'La fecha de checkOut debió actualizarse').toBe('2026-12-07T12:00:00');
    expect(body.guestsCount, 'La cantidad de huéspedes debió actualizarse a 3').toBe(3);
    expect(body.notes, 'Las notas debieron actualizarse').toBe('Notas actualizadas (ATDD CA-004)');

    console.log(`\n✅ CA-004 PASS → Reserva ${initial.id} actualizada correctamente\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-005 — CONSULTAR RESERVAS POR HUÉSPED
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-005 | Debe devolver el listado de reservas de un huésped específico', async () => {
    // ── ARRANGE: Crear huésped exclusivo para este test ─────────────
    const customGuestId = await reservationPage.createGuest({
      name:           `Huésped CA-005 ${Date.now()}`,
      identification: `CA005-${Date.now()}`,
      email:          `ca005.${Date.now()}@bookingya.com`,
    });

    // Crear dos reservas para este nuevo huésped
    await reservationPage.createReservation({
      guestId: customGuestId,
      roomId,
      checkIn: '2027-01-01T14:00:00',
      checkOut: '2027-01-05T12:00:00',
      guestsCount: 1,
    });
    
    await reservationPage.createReservation({
      guestId: customGuestId,
      roomId,
      checkIn: '2027-02-01T14:00:00',
      checkOut: '2027-02-05T12:00:00',
      guestsCount: 1,
    });

    // ── ACT: Consultar reservas por huésped ────────────────────────────────
    const { status, body } = await reservationPage.getReservationsByGuestId(customGuestId);

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(status, 'Debe responder HTTP 200 OK').toBe(200);
    expect(Array.isArray(body), 'Debe retornar un arreglo de reservas').toBe(true);
    expect(body.length, 'Debe haber exactamente 2 reservas para este huésped').toBe(2);
    expect(body[0].guestId, 'La reserva 1 debe pertenecer al huésped consultado').toBe(customGuestId);
    expect(body[1].guestId, 'La reserva 2 debe pertenecer al huésped consultado').toBe(customGuestId);

    console.log(`\n✅ CA-005 PASS → Listado de ${body.length} reservas obtenido para el huésped\n`);
  });

  // ─────────────────────────────────────────────────────────────────────────
  //  CA-006 — ELIMINAR RESERVA
  // ─────────────────────────────────────────────────────────────────────────
  test('CA-006 | Debe eliminar una reserva y confirmar que ya no existe', async () => {
    // ── ARRANGE: Crear una reserva que luego eliminaremos ─────────────
    const { body: toDelete } = await reservationPage.createReservation({
      guestId,
      roomId,
      checkIn:     '2027-03-01T14:00:00',
      checkOut:    '2027-03-05T12:00:00',
      guestsCount: 1,
      notes:       'Reserva para eliminar (ATDD CA-006)',
    });
    const deleteId = toDelete.id;

    // ── ACT: Eliminar la reserva ───────────────────────────────────────────
    const { status: deleteStatus } = await reservationPage.deleteReservation(deleteId);

    // ── ASSERT ──────────────────────────────────────────────────────────────
    expect(deleteStatus, 'Debe responder HTTP 200 OK al eliminar').toBe(200);

    // Verificamos que realmente se eliminó intentando consultarla
    const checkResponse = await reservationPage.getReservationById(deleteId);
    
    // Spring Data Rest lanza típicamente un 404 Not Found o un 500 NoSuchElementException si la lógica falla
    // En el proyecto BookingYa (TDD), si no existe, la lógica arroja una excepción Business o EntityNotFound
    expect(checkResponse.status, 'Al consultar una reserva eliminada debe dar error').not.toBe(200);

    console.log(`\n✅ CA-006 PASS → Reserva ${deleteId} eliminada correctamente del sistema\n`);
  });
});
