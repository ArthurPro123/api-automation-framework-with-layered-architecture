// TypingIT

package com.codesn.checks;

import com.codesn.payloads.Booking;
import com.codesn.payloads.BookingDates;
import com.codesn.payloads.BookingResponse;
import com.codesn.payloads.Auth;

import com.codesn.requests.BookingApi;
import com.codesn.requests.AuthApi;

import io.restassured.response.Response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.BeforeAll;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.codesn.utils.ApiLogger;
import com.codesn.utils.WaitForService;


public class TypingIT {

    @Test
    @Tag("SLO")
    public void getBookingsReturns200() {

        Response response = BookingApi.getBookingSummary();
        assertEquals(200, response.getStatusCode());
        assertTrue(response.getContentType().contains("application/json"));

        List<Map<String, Object>> bookingSummaries = response.jsonPath().getList("$"); // "$" means "the root of the JSON document".

        for (Map<String, Object> summary : bookingSummaries) {

            assertTrue(summary.containsKey("bookingid"));
            Object id = summary.get("bookingid");
            assertTrue((Integer) id > 0);
        }

    }


    @Test
    @Tag("regression")
    public void postBookingReturns201() {

        BookingDates dates = new BookingDates(
            LocalDate.of(2025, 6, 1),
            LocalDate.of(2025, 6, 8)
        );

        Booking payload = new Booking(
            "Ma",
            "Tw",
            "j@m.com", "54234-34-33", 
            50, true, dates, "Breakfast"
        );

        Response postResponse = BookingApi.postBooking(payload);
        ApiLogger.log("Creating Booking", postResponse);
        assertEquals(200, postResponse.getStatusCode());

        int bookingId = postResponse.jsonPath().getInt("bookingid");
        ApiLogger.log("bookingId", bookingId);
        assertTrue(bookingId > 0);

        // Ver. that the booking was saved:
        Response getResponse = BookingApi.getBookingById(bookingId);
        assertEquals(200, getResponse.getStatusCode());
        assertTrue(getResponse.jsonPath().getBoolean("depositpaid"));
        assertEquals(50, getResponse.jsonPath().getInt("totalprice"));
        assertEquals("Ma", getResponse.jsonPath().getString("firstname"));
        assertEquals("Tw", getResponse.jsonPath().getString("lastname"));
        assertEquals("Breakfast", getResponse.jsonPath().getString("additionalneeds"));
    }


    @Test
    public void deleteBookingReturns202() {

        BookingDates dates = new BookingDates(
            LocalDate.of(2028, 6, 1),
            LocalDate.of(2028, 6, 8)
        );

        Booking payload = new Booking(
            "Ma",
            "Tw",
            "j@m.com", "54234-34-33", 
            50, true, dates, "Breakfast"
        );

        Response bookingResponse = BookingApi.postBooking(payload);
        // BookingResponse createdBookingResponse = bookingResponse.as(BookingResponse.class);
        BookingResponse createdBooking = bookingResponse.as(BookingResponse.class);

        Auth auth = new Auth("admin", "password123");
        Response authResponse = AuthApi.postAuth(auth);
        assertEquals(200, authResponse.getStatusCode());

        String authToken = authResponse.jsonPath().getString("token");

        ApiLogger.log("auth token", authToken);

        Response deleteResponse = BookingApi.deleteBooking(
            // createdBookingResponse.getBookingId(),
            bookingResponse.jsonPath().getInt("bookingid"),
            authToken
        );

        assertEquals(201, deleteResponse.getStatusCode());

        // Verify the booking no longer exists:
        Response getResponse = BookingApi.getBookingById(
            // createdBookingResponse.getBookingId()
            createdBooking.getBookingId()
        );
        assertEquals(404, getResponse.getStatusCode());

    }

}
