Feature: Gestión de Reservas
  Como sistema de reservas
  Quiero gestionar el ciclo de vida de una reserva
  Para que los huéspedes puedan crear, consultar, actualizar y cancelar sus estadías

  Background:
    Given que existe un huésped con identificación "12345678" y email "juan@example.com"
    And que existe una habitación con código "BDD-ROOM-001"

  # ─────────────────────────────────────────────
  # TEST 1: CREATE - Crear una reserva válida
  # ─────────────────────────────────────────────
  Scenario: Crear una reserva válida (Happy Path)
    When el huésped crea una reserva para los próximos 1 a 3 días con 2 huéspedes y nota "Reserva BDD"
    Then la reserva debe ser creada exitosamente
    And la reserva debe tener 2 huéspedes
    And la reserva debe tener la nota "Reserva BDD"

  # ─────────────────────────────────────────────
  # TEST 2: READ - Obtener reserva por ID
  # ─────────────────────────────────────────────
  Scenario: Obtener una reserva por ID (Happy Path)
    Given que existe una reserva guardada con 1 huésped y nota "Test retrieve"
    When se busca la reserva por su ID
    Then la reserva debe ser encontrada exitosamente
    And la reserva debe tener 1 huéspedes

  # ─────────────────────────────────────────────
  # TEST 3: UPDATE - Actualizar una reserva
  # ─────────────────────────────────────────────
  Scenario: Actualizar una reserva existente (Happy Path)
    Given que existe una reserva guardada con 1 huésped y nota "Nota original"
    When se actualiza la reserva con 2 huéspedes y nota "Nota actualizada"
    Then la reserva debe ser actualizada exitosamente
    And la reserva debe tener 2 huéspedes
    And la reserva debe tener la nota "Nota actualizada"

  # ─────────────────────────────────────────────
  # TEST 4: DELETE - Eliminar una reserva
  # ─────────────────────────────────────────────
  Scenario: Eliminar una reserva existente (Happy Path)
    Given que existe una reserva guardada con 1 huésped y nota "Para eliminar"
    When se elimina la reserva
    Then la reserva ya no debe existir en el sistema

  # ─────────────────────────────────────────────
  # TEST 5: GET ALL - Obtener todas las reservas
  # ─────────────────────────────────────────────
  Scenario: Obtener todas las reservas (Happy Path)
    Given que existen 3 reservas creadas en el sistema
    When se consultan todas las reservas
    Then el sistema debe retornar exactamente 3 reservas

  # ─────────────────────────────────────────────
  # TEST 6: GET BY GUEST ID
  # ─────────────────────────────────────────────
  Scenario: Obtener reservas por ID de huésped (Happy Path)
    Given que existen 2 reservas para el mismo huésped
    When se consultan las reservas del huésped
    Then el sistema debe retornar exactamente 2 reservas del huésped
    And todas las reservas deben pertenecer al mismo huésped

  # ─────────────────────────────────────────────
  # TEST 7: GET BY ROOM ID
  # ─────────────────────────────────────────────
  Scenario: Obtener reservas por ID de habitación (Happy Path)
    Given que existen 2 reservas para la misma habitación
    When se consultan las reservas de la habitación
    Then el sistema debe retornar exactamente 2 reservas de la habitación
    And todas las reservas deben pertenecer a la misma habitación

  # ─────────────────────────────────────────────
  # TEST 8: IS ROOM AVAILABLE
  # ─────────────────────────────────────────────
  Scenario: Verificar disponibilidad de habitación (Happy Path)
    Given que existe una reserva para la habitación del día 1 al día 3
    When se verifica disponibilidad de la habitación a partir del día 4
    Then la habitación debe estar disponible en esas fechas

  # ─────────────────────────────────────────────
  # TEST 9: IS ROOM AVAILABLE (SAD PATH)
  # ─────────────────────────────────────────────
  Scenario: Rechazar disponibilidad si las fechas se cruzan (Sad Path)
    Given que existe una reserva para la habitación del día 1 al día 3
    When se verifica disponibilidad de la habitación en las mismas fechas
    Then la habitación NO debe estar disponible
