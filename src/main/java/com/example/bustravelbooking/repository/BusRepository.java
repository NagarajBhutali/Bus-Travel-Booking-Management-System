package com.example.bustravelbooking.repository;

import com.example.bustravelbooking.entity.BusBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<BusBooking, Integer> {

    // Report: Route (source + destination)
    List<BusBooking> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);

    // Report: Travel date
    List<BusBooking> findByTravelDate(LocalDate travelDate);

    // Report: Passenger name
    List<BusBooking> findByPassengerNameIgnoreCase(String passengerName);

    // Duplicate seat check (new booking)
    boolean existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(String busNumber, LocalDate travelDate,
                                                                 Integer seatNumber);

    // Duplicate seat check (update - ignore the booking being edited)
    boolean existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(String busNumber,
                                                                                LocalDate travelDate,
                                                                                Integer seatNumber,
                                                                                Integer bookingId);
}
