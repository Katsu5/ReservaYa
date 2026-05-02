-- Insertar huéspedes de prueba
INSERT INTO guest (id, name, identification, email) VALUES 
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Juan Perez', '123456789', 'juan.perez@example.com'),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'Maria Gomez', '987654321', 'maria.gomez@example.com');

-- Insertar habitaciones de prueba
INSERT INTO room (id, code, name, city, max_guests, nightly_price, available) VALUES 
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'ROOM-101', 'Habitación Standard', 'Bogotá', 2, 100.00, true),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'ROOM-102', 'Suite Presidencial', 'Medellín', 4, 350.00, true),
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'ROOM-201', 'Habitación Doble', 'Cali', 2, 150.00, true);
