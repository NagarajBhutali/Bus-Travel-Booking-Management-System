package com.example.bustravelbooking.controller;

import com.example.bustravelbooking.dto.BusBookingDTO;
import com.example.bustravelbooking.service.BusBookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bus-bookings")
public class BusBookingController {

    private final BusBookingService service;

    public BusBookingController(BusBookingService service) {
        this.service = service;
    }

    // TicketAdd -> POST /api/v1/bus-bookings -> 201
    @PostMapping
    public ResponseEntity<BusBookingDTO> addTicket(@Valid @RequestBody BusBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addTicket(dto));
    }

    // TicketDisplay -> GET /api/v1/bus-bookings -> 200
    @GetMapping
    public ResponseEntity<List<BusBookingDTO>> getAllTickets() {
        return ResponseEntity.ok(service.getAllTickets());
    }

    // TicketGetById -> GET /api/v1/bus-bookings/{id} -> 200
    @GetMapping("/{id}")
    public ResponseEntity<BusBookingDTO> getTicketById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.getTicketById(id));
    }

    // TicketUpdate -> PUT /api/v1/bus-bookings/{id} -> 200
    @PutMapping("/{id}")
    public ResponseEntity<BusBookingDTO> updateTicket(@PathVariable("id") Integer id,
                                                      @Valid @RequestBody BusBookingDTO dto) {
        return ResponseEntity.ok(service.updateTicket(id, dto));
    }

    // TicketCancel -> DELETE /api/v1/bus-bookings/{id} -> 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelTicket(@PathVariable("id") Integer id) {
        service.cancelTicket(id);
        return ResponseEntity.noContent().build();
    }

    // Report: Route -> GET /api/v1/bus-bookings/reports/route?source=&dest=
    @GetMapping("/reports/route")
    public ResponseEntity<List<BusBookingDTO>> reportByRoute(@RequestParam("source") String source,
                                                             @RequestParam("dest") String dest) {
        return ResponseEntity.ok(service.getByRoute(source, dest));
    }

    // Report: Date -> GET /api/v1/bus-bookings/reports/date?travelDate=yyyy-MM-dd
    @GetMapping("/reports/date")
    public ResponseEntity<List<BusBookingDTO>> reportByDate(
            @RequestParam("travelDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate) {
        return ResponseEntity.ok(service.getByTravelDate(travelDate));
    }

    // Report: Passenger -> GET /api/v1/bus-bookings/reports/passenger?passengerName=
    @GetMapping("/reports/passenger")
    public ResponseEntity<List<BusBookingDTO>> reportByPassenger(@RequestParam("passengerName") String passengerName) {
        return ResponseEntity.ok(service.getByPassengerName(passengerName));
    }
}
