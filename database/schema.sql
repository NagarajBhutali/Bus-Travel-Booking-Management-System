-- Bus Travel Booking Management System - MySQL schema
-- Run this in MySQL Workbench (or let Spring Boot create the table automatically).

CREATE DATABASE IF NOT EXISTS bus_booking_db;
USE bus_booking_db;

CREATE TABLE IF NOT EXISTS BusBookings (
    BookingID      INT            PRIMARY KEY AUTO_INCREMENT,
    PassengerName  VARCHAR(100)   NOT NULL,
    BusNumber      VARCHAR(20)    NOT NULL,
    Source         VARCHAR(50)    NOT NULL,
    Destination    VARCHAR(50)    NOT NULL,
    TravelDate     DATE           NOT NULL,
    SeatNumber     INT            NOT NULL,
    TicketFare     DECIMAL(10,2)  NOT NULL,
    CONSTRAINT chk_seat_range    CHECK (SeatNumber BETWEEN 1 AND 50),
    CONSTRAINT chk_src_dest      CHECK (Source <> Destination),
    CONSTRAINT chk_fare_positive CHECK (TicketFare > 0),
    CONSTRAINT uq_bus_date_seat  UNIQUE (BusNumber, TravelDate, SeatNumber)
);

-- Sample data (future dates so they pass validation when edited)
INSERT INTO BusBookings (PassengerName, BusNumber, Source, Destination, TravelDate, SeatNumber, TicketFare) VALUES
('Nagaraj Ramesh', 'KA-01-F-1234', 'Bengaluru', 'Mysuru',    '2026-12-10', 12, 350.00),
('Aditya B',       'KA-01-F-1234', 'Bengaluru', 'Mysuru',    '2026-12-10', 13, 350.00),
('Disha',          'KA-19-F-5678', 'Mangaluru', 'Bengaluru', '2026-12-15',  5, 750.00),
('Keerthan M',     'KA-25-F-9090', 'Hubballi',  'Belagavi',  '2026-12-20', 30, 220.00);

SELECT * FROM BusBookings;
