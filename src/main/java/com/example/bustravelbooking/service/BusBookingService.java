package com.example.bustravelbooking.service;

import com.example.bustravelbooking.dto.BusBookingDTO;

import java.time.LocalDate;
import java.util.List;

public interface BusBookingService {

    BusBookingDTO addTicket(BusBookingDTO dto);

    List<BusBookingDTO> getAllTickets();

    BusBookingDTO getTicketById(Integer id);

    BusBookingDTO updateTicket(Integer id, BusBookingDTO dto);

    void cancelTicket(Integer id);

    List<BusBookingDTO> getByRoute(String source, String destination);

    List<BusBookingDTO> getByTravelDate(LocalDate travelDate);

    List<BusBookingDTO> getByPassengerName(String passengerName);
}
