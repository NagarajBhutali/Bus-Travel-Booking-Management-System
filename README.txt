BUS TRAVEL BOOKING MANAGEMENT SYSTEM  (Spring Boot 3 + MySQL + HTML/Bootstrap/JS)
================================================================================

1. DATABASE (MySQL Workbench)

   - Open database/schema.sql in MySQL Workbench and run it (lightning icon).
     This creates bus_booking_db, the BusBookings table and 4 sample tickets.
   - (Optional) If you skip this, Spring Boot will create the DB and table itself.

2. CONFIGURE

   - Open src/main/resources/application.properties
   - Already set to username root / password root123. Change it if yours differs.
   - Change spring.datasource.username if you do not use "root".

3. IMPORT INTO SPRING TOOLS FOR ECLIPSE (STS)

   - File > Import > Maven > Existing Maven Projects > select this folder > Finish
   - Wait for Maven to download dependencies (needs internet the first time).
   - Requires JDK 17 or newer.

4. RUN

   - Right-click BusTravelBookingApplication.java > Run As > Spring Boot App
     (or: mvn spring-boot:run)
   - Open http://localhost:8080  in your browser.

5. REST API  (base: /api/v1/bus-bookings)

   Operation      Method  Path                                              Status
   TicketAdd      POST    /api/v1/bus-bookings                               201
   TicketDisplay  GET     /api/v1/bus-bookings                               200
   TicketGetById  GET     /api/v1/bus-bookings/{id}                          200
   TicketUpdate   PUT     /api/v1/bus-bookings/{id}                          200
   TicketCancel   DELETE  /api/v1/bus-bookings/{id}                          204
   Rep: Route     GET     /api/v1/bus-bookings/reports/route?source=&dest=   200
   Rep: Date      GET     /api/v1/bus-bookings/reports/date?travelDate=YYYY-MM-DD  200
   Rep: Passenger GET     /api/v1/bus-bookings/reports/passenger?passengerName=    200

   Errors: 400 (validation), 404 (booking not found), 409 (seat already booked)

   Sample POST body (Postman > Body > raw > JSON):
   {
     "passengerName": "Nagaraj Ramesh",
     "busNumber": "KA-01-F-1234",
     "source": "Bengaluru",
     "destination": "Mysuru",
     "travelDate": "2026-12-10",
     "seatNumber": 14,
     "ticketFare": 350.00
   }

6. BUSINESS RULES (Service layer)

   - Source must not equal Destination (case-insensitive)
   - SeatNumber must be 1-50
   - TravelDate must be today or a future date
   - No duplicate seat on the same bus for the same travel date (checked on add AND update)

7. PROJECT STRUCTURE (4 layers)

   controller/BusBookingController        - Layer 1: REST endpoints
   service/BusBookingService (+ impl)      - Layer 2: validations, duplicate seat check
   repository/BusRepository, entity/BusBooking - Layer 3: Spring Data JPA
   database/schema.sql                     - Layer 4: MySQL schema
   dto/BusBookingDTO                       - request/response object with validation
   exception/*                             - custom exceptions + global JSON error handler
   resources/static (index.html, css, js)  - Bootstrap frontend

8. TESTS

   src/test/.../BusBookingApiTests.java runs every endpoint and rule against an
   in-memory H2 database (no MySQL needed): Right-click > Run As > JUnit Test, or mvn test.

=================================================================================================================================

Screenshot:

Dashboard :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20093213.png

By Route :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20101948.png

By Travel Date :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20102014.png

By Passenger Name :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20102105.png

Edit Ticket :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20102142.png

Cancel Ticket :

https://github.com/NagarajBhutali/Bus-Travel-Booking-Management-System/blob/master/Screenshot%202026-12-07%20102204.png


Live Link :

https://bus-travel-booking-management-system-production-20a8dea1.up.railway.app



