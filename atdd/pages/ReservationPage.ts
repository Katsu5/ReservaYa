import { APIRequestContext } from '@playwright/test';

// ─────────────────────────────────────────────────────────────────────────────
// DTOs  (espejo de los modelos Java)
// ─────────────────────────────────────────────────────────────────────────────

export interface GuestDto {
  name: string;
  identification: string;
  email: string;
}

export interface RoomDto {
  code: string;
  name: string;
  city: string;
  nightlyPrice: number;
  maxGuests: number;
  available: boolean;
}

export interface ReservationDto {
  guestId: string;
  roomId: string;
  checkIn: string;   // ISO-8601: "2026-06-10T14:00:00"
  checkOut: string;
  guestsCount: number;
  notes?: string;
}

export interface ReservationResponse {
  id: string;
  guestId: string;
  roomId: string;
  checkIn: string;
  checkOut: string;
  guestsCount: number;
  notes: string;
}

// ─────────────────────────────────────────────────────────────────────────────
//  PAGE OBJECT MODEL  —  ReservationPage
//  Encapsula toda la interacción con la API REST de BookingYa.
//  Cada método representa una ACCIÓN de usuario (crear, consultar, verificar).
// ─────────────────────────────────────────────────────────────────────────────

export class ReservationPage {
  constructor(private readonly request: APIRequestContext) {}

  // ── Setup helpers (Arrange de cada test) ─────────────────────────────────

  /**
   * Crea un huésped de prueba en el sistema.
   * Retorna el UUID asignado por la API.
   */
  async createGuest(data: GuestDto): Promise<string> {
    const response = await this.request.post('/guest', { data });
    if (!response.ok()) {
      throw new Error(`createGuest falló [${response.status()}]: ${await response.text()}`);
    }
    const body = await response.json();
    return body.id as string;
  }

  /**
   * Crea una habitación de prueba en el sistema.
   * Retorna el UUID asignado por la API.
   */
  async createRoom(data: RoomDto): Promise<string> {
    const response = await this.request.post('/room', { data });
    if (!response.ok()) {
      throw new Error(`createRoom falló [${response.status()}]: ${await response.text()}`);
    }
    const body = await response.json();
    return body.id as string;
  }

  // ── Acciones principales (Act de cada test) ───────────────────────────────

  /**
   * CA-001: Envía una solicitud de creación de reserva.
   * Retorna el objeto de respuesta completo para la aserción.
   */
  async createReservation(data: ReservationDto): Promise<{ status: number; body: ReservationResponse }> {
    const response = await this.request.post('/reservation', { data });
    const body = await response.json();
    return { status: response.status(), body };
  }

  /**
   * CA-002: Consulta una reserva por su ID.
   * Retorna el objeto de respuesta completo para la aserción.
   */
  async getReservationById(id: string): Promise<{ status: number; body: ReservationResponse }> {
    const response = await this.request.get(`/reservation/${id}`);
    const body = await response.json();
    return { status: response.status(), body };
  }

  /**
   * CA-003: Verifica la disponibilidad de una habitación en un rango de fechas.
   * Retorna true si está disponible, false si ya está reservada.
   */
  async checkRoomAvailability(
    roomId: string,
    checkIn: string,
    checkOut: string,
  ): Promise<{ status: number; available: boolean }> {
    const response = await this.request.get(
      `/reservation/availability/room/${roomId}?checkIn=${checkIn}&checkOut=${checkOut}`,
    );
    const body = await response.json();
    return { status: response.status(), available: body.available as boolean };
  }

  /**
   * CA-004: Actualiza una reserva existente.
   */
  async updateReservation(id: string, data: ReservationDto): Promise<{ status: number; body: ReservationResponse }> {
    const response = await this.request.put(`/reservation/${id}`, { data });
    const body = await response.json();
    return { status: response.status(), body };
  }

  /**
   * CA-005: Consulta todas las reservas asociadas a un huésped.
   */
  async getReservationsByGuestId(guestId: string): Promise<{ status: number; body: ReservationResponse[] }> {
    const response = await this.request.get(`/reservation/guest/${guestId}`);
    const body = await response.json();
    return { status: response.status(), body };
  }

  /**
   * CA-006: Elimina una reserva del sistema.
   */
  async deleteReservation(id: string): Promise<{ status: number }> {
    const response = await this.request.delete(`/reservation/${id}`);
    return { status: response.status() };
  }
}
