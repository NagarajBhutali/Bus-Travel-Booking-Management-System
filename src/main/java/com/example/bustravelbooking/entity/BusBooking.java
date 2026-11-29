package com.example.bustravelbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA entity mapped to the BusBookings table.
 */
@Entity
@Table(name = "BusBookings",
        uniqueConstraints = @UniqueConstraint(name = "uq_bus_date_seat",
                columnNames = {"BusNumber", "TravelDate", "SeatNumber"}))
public class BusBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingId;

    @Column(name = "PassengerName", length = 100, nullable = false)
    private String passengerName;

    @Column(name = "BusNumber", length = 20, nullable = false)
    private String busNumber;

    @Column(name = "Source", length = 50, nullable = false)
    private String source;

    @Column(name = "Destination", length = 50, nullable = false)
    private String destination;

    @Column(name = "TravelDate", nullable = false)
    private LocalDate travelDate;

    @Column(name = "SeatNumber", nullable = false)
    private Integer seatNumber;

    @Column(name = "TicketFare", precision = 10, scale = 2, nullable = false)
    private BigDecimal ticketFare;

    public BusBooking() {
    }

    public BusBooking(Integer bookingId, String passengerName, String busNumber, String source,
                      String destination, LocalDate travelDate, Integer seatNumber, BigDecimal ticketFare) {
        this.bookingId = bookingId;
        this.passengerName = passengerName;
        this.busNumber = busNumber;
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
        this.seatNumber = seatNumber;
        this.ticketFare = ticketFare;
    }

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }

    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }

    public BigDecimal getTicketFare() { return ticketFare; }
    public void setTicketFare(BigDecimal ticketFare) { this.ticketFare = ticketFare; }
}
