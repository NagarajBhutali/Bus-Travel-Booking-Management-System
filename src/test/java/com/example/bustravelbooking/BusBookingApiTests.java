package com.example.bustravelbooking;

import com.example.bustravelbooking.repository.BusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BusBookingApiTests {

    private static final String API = "/api/v1/bus-bookings";

    @Autowired MockMvc mvc;
    @Autowired BusRepository repo;

    private final String future = LocalDate.now().plusDays(5).toString();

    @BeforeEach
    void clean() { repo.deleteAll(); }

    private String json(String name, String bus, String src, String dst, String date, int seat, String fare) {
        return """
            {"passengerName":"%s","busNumber":"%s","source":"%s","destination":"%s",
             "travelDate":"%s","seatNumber":%d,"ticketFare":%s}""".formatted(name, bus, src, dst, date, seat, fare);
    }

    private int create(String body) throws Exception {
        String res = mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return Integer.parseInt(res.replaceAll(".*\"bookingId\":(\\d+).*", "$1"));
    }

    @Test
    void fullCrudFlow() throws Exception {
        int id = create(json("Nagaraj", "ka-01-f-1234", "Bengaluru", "Mysuru", future, 12, "350.00"));

        mvc.perform(get(API)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get(API + "/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.busNumber").value("KA-01-F-1234"))
                .andExpect(jsonPath("$.travelDate").value(future));

        mvc.perform(put(API + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Nagaraj R", "KA-01-F-1234", "Bengaluru", "Mysuru", future, 12, "400.50")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ticketFare").value(400.50))
                .andExpect(jsonPath("$.passengerName").value("Nagaraj R"));

        mvc.perform(delete(API + "/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(API + "/" + id)).andExpect(status().isNotFound());
        mvc.perform(delete(API + "/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void validations() throws Exception {
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(json("A", "B1", "Mysuru", "mysuru", future, 1, "10")))
                .andExpect(status().isBadRequest());
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(json("A", "B1", "X", "Y", future, 51, "10")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.seatNumber").exists());
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(json("A", "B1", "X", "Y", LocalDate.now().minusDays(1).toString(), 5, "10")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.travelDate").exists());
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "B1", "X", "Y", future, 5, "0")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateSeatCheck() throws Exception {
        create(json("A", "BUS1", "X", "Y", future, 7, "100"));
        mvc.perform(post(API).contentType(MediaType.APPLICATION_JSON)
                        .content(json("B", "bus1", "X", "Y", future, 7, "100")))
                .andExpect(status().isConflict());
        // same seat, different bus -> OK
        create(json("C", "BUS2", "X", "Y", future, 7, "100"));
        // updating a booking with its own seat -> OK
        int id = create(json("D", "BUS1", "X", "Y", future, 8, "100"));
        mvc.perform(put(API + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Dee", "BUS1", "X", "Y", future, 8, "120")))
                .andExpect(status().isOk());
        // moving it onto a taken seat -> conflict
        mvc.perform(put(API + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Dee", "BUS1", "X", "Y", future, 7, "120")))
                .andExpect(status().isConflict());
    }

    @Test
    void reports() throws Exception {
        create(json("Disha", "B1", "Bengaluru", "Mysuru", future, 1, "100"));
        create(json("disha", "B1", "Bengaluru", "Mysuru", future, 2, "100"));
        create(json("Keerthan", "B2", "Hubballi", "Belagavi", LocalDate.now().plusDays(9).toString(), 3, "100"));

        mvc.perform(get(API + "/reports/route").param("source", "bengaluru").param("dest", "MYSURU"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get(API + "/reports/date").param("travelDate", future))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get(API + "/reports/passenger").param("passengerName", "DISHA"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get(API + "/reports/route").param("source", "X"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(API + "/reports/date").param("travelDate", "bad"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void frontendServed() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/js/app.js")).andExpect(status().isOk());
    }
}
