package com.example.bustravelbooking.service.impl;

import com.example.bustravelbooking.dto.BusBookingDTO;
import com.example.bustravelbooking.entity.BusBooking;
import com.example.bustravelbooking.exception.BookingNotFoundException;
import com.example.bustravelbooking.exception.DuplicateSeatException;
import com.example.bustravelbooking.exception.InvalidBookingException;
import com.example.bustravelbooking.repository.BusRepository;
import com.example.bustravelbooking.service.BusBookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BusBookingServiceImpl implements BusBookingService {

    private static final int MIN_SEAT = 1;
    private static final int MAX_SEAT = 50;

    private final BusRepository busRepository;

    public BusBookingServiceImpl(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    public BusBookingDTO addTicket(BusBookingDTO dto) {
        normalize(dto);
        validateBusinessRules(dto);
        if (busRepository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumber(
                dto.getBusNumber(), dto.getTravelDate(), dto.getSeatNumber())) {
            throw duplicateSeat(dto);
        }
        BusBooking saved = busRepository.save(toEntity(dto, new BusBooking()));
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> getAllTickets() {
        return busRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BusBookingDTO getTicketById(Integer id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public BusBookingDTO updateTicket(Integer id, BusBookingDTO dto) {
        BusBooking existing = findOrThrow(id);
        normalize(dto);
        validateBusinessRules(dto);
        if (busRepository.existsByBusNumberIgnoreCaseAndTravelDateAndSeatNumberAndBookingIdNot(
                dto.getBusNumber(), dto.getTravelDate(), dto.getSeatNumber(), id)) {
            throw duplicateSeat(dto);
        }
        BusBooking updated = busRepository.save(toEntity(dto, existing));
        return toDto(updated);
    }

    @Override
    public void cancelTicket(Integer id) {
        BusBooking existing = findOrThrow(id);
        busRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> getByRoute(String source, String destination) {
        if (isBlank(source) || isBlank(destination)) {
            throw new InvalidBookingException("Both source and dest query parameters are required");
        }
        return busRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source.trim(), destination.trim())
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> getByTravelDate(LocalDate travelDate) {
        if (travelDate == null) {
            throw new InvalidBookingException("travelDate query parameter is required (yyyy-MM-dd)");
        }
        return busRepository.findByTravelDate(travelDate).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusBookingDTO> getByPassengerName(String passengerName) {
        if (isBlank(passengerName)) {
            throw new InvalidBookingException("passengerName query parameter is required");
        }
        return busRepository.findByPassengerNameIgnoreCase(passengerName.trim())
                .stream().map(this::toDto).toList();
    }

    // ---------------------------------------------------------------- helpers

    /** Business rules from the specification (also re-checked here in case DTO validation is bypassed). */
    private void validateBusinessRules(BusBookingDTO dto) {
        if (dto.getSource().equalsIgnoreCase(dto.getDestination())) {
            throw new InvalidBookingException("Source and destination cannot be the same");
        }
        if (dto.getSeatNumber() < MIN_SEAT || dto.getSeatNumber() > MAX_SEAT) {
            throw new InvalidBookingException("Seat number must be between " + MIN_SEAT + " and " + MAX_SEAT);
        }
        if (dto.getTravelDate().isBefore(LocalDate.now())) {
            throw new InvalidBookingException("Travel date must be today or a future date");
        }
    }

    private void normalize(BusBookingDTO dto) {
        dto.setPassengerName(dto.getPassengerName().trim());
        dto.setBusNumber(dto.getBusNumber().trim().toUpperCase());
        dto.setSource(dto.getSource().trim());
        dto.setDestination(dto.getDestination().trim());
    }

    private DuplicateSeatException duplicateSeat(BusBookingDTO dto) {
        return new DuplicateSeatException("Seat " + dto.getSeatNumber() + " on bus " + dto.getBusNumber()
                + " is already booked for " + dto.getTravelDate());
    }

    private BusBooking findOrThrow(Integer id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + id));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private BusBooking toEntity(BusBookingDTO dto, BusBooking entity) {
        entity.setPassengerName(dto.getPassengerName());
        entity.setBusNumber(dto.getBusNumber());
        entity.setSource(dto.getSource());
        entity.setDestination(dto.getDestination());
        entity.setTravelDate(dto.getTravelDate());
        entity.setSeatNumber(dto.getSeatNumber());
        entity.setTicketFare(dto.getTicketFare());
        return entity;
    }

    private BusBookingDTO toDto(BusBooking e) {
        return new BusBookingDTO(e.getBookingId(), e.getPassengerName(), e.getBusNumber(), e.getSource(),
                e.getDestination(), e.getTravelDate(), e.getSeatNumber(), e.getTicketFare());
    }
}
