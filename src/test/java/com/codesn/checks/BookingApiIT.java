package com.codesn.checks;

import com.codesn.payloads.Auth;
import com.codesn.payloads.Booking;
import com.codesn.payloads.BookingDates;
import com.codesn.payloads.BookingResponse;

import com.codesn.requests.AuthApi;
import com.codesn.requests.BookingApi;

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


public class BookingApiIT {

    @BeforeAll
    public static void setup() throws InterruptedException {
        WaitForService.waitUntilAvailable(BookingApi.baseApiUrl, 20);
    }


    @Test
    @Tag("smoke")
    @Tag("regression")
    @Tag("SLO")
    public void getBookingSummaryReturns200() {

        Response response = BookingApi.getBookingSummary();

        assertEquals(200, response.getStatusCode());

        // Extra checks:

        // Check that the response is JSON:
        assertTrue(response.getContentType().contains("application/json"));

        // Verify that every booking summary contains a positive bookingid:
        List<Map<String, Object>> bookingSummaries = response.jsonPath().getList("$"); // "$" means "the root of the JSON document".

        for (Map<String, Object> summary : bookingSummaries) {

            assertTrue(summary.containsKey("bookingid"),
                    "Each summary entry should contain 'bookingid'");

            Object id = summary.get("bookingid");
            assertTrue((Integer) id > 0, "bookingid should be greater than 0");
        }

    }


    @Test
    @Tag("smoke")
    @Tag("regression")
    public void postBookingReturns201() {

        BookingDates dates = new BookingDates(
                LocalDate.of( 2027 , 1 , 1 ),
                LocalDate.of( 2027 , 1 , 3 )
        );

        Booking payload = new Booking(
            "Mark",
            "Twain",
            "joe@mail.com",
            "0544-04-05-05",
            120,
            true,
            dates,
            "Breakfast"
        );

        Response postResponse = BookingApi.postBooking(payload);

        ApiLogger.log("Create Booking", postResponse);

        // assertEquals(201, response.getStatusCode());
        assertEquals(200, postResponse.getStatusCode()); // Normally should be 201.

        // Verify that a bookingid was returned:
        int bookingId = postResponse.jsonPath().getInt("bookingid");
        assertTrue(bookingId > 0, "bookingid should be greater than 0");


        // Verify that the booking was saved:
        Response getResponse = BookingApi.getBookingById(bookingId);

        assertEquals(200, getResponse.getStatusCode());
        assertTrue(getResponse.jsonPath().getBoolean("depositpaid"));
        assertEquals(120, getResponse.jsonPath().getInt("totalprice"));
        assertEquals("Mark", getResponse.jsonPath().getString("firstname"));
        assertEquals("Twain", getResponse.jsonPath().getString("lastname"));
        assertEquals("Breakfast", getResponse.jsonPath().getString("additionalneeds"));

    }


    @Test
    @Tag("smoke")
    @Tag("regression")
    public void deleteBookingReturns202() {

        BookingDates dates = new BookingDates(
                LocalDate.of( 2027 , 2 , 1 ),
                LocalDate.of( 2027 , 2 , 3 )
        );

        Booking payload = new Booking(
                // 1,
                "Mark",
                "Twain",
                "user@mail.com",
                "0544-04-05-05",
                120,
                true,
                dates,
                "Breakfast"
        );

        Response bookingResponse = BookingApi.postBooking(payload);
        BookingResponse createdBookingResponse = bookingResponse.as(BookingResponse.class);

        Auth auth = new Auth("admin", "password123");

        Response authResponse = AuthApi.postAuth(auth);
        String authToken = authResponse.then().extract().path("token");

        // For debugging:
        ApiLogger.log("authToken:", authToken);

        Response deleteResponse = BookingApi.deleteBooking(
                createdBookingResponse.getBookingId(),
                authToken);

        // assertEquals(202, deleteResponse.getStatusCode());
        assertEquals(201, deleteResponse.getStatusCode()); // Normally should be 202.

        // Verify the booking no longer exists:
        int bookingId = createdBookingResponse.getBookingId();
        Response getResponse = BookingApi.getBookingById(bookingId);
        assertEquals(404, getResponse.getStatusCode());
    }

}
