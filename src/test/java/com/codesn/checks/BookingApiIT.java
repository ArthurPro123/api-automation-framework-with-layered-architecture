package com.codesn.checks;

import com.codesn.payloads.Auth;
import com.codesn.payloads.Booking;
import com.codesn.payloads.BookingDates;
import com.codesn.payloads.CreatedBookingResponse;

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

        ApiLogger.log("Booking Created", postResponse);

        // assertEquals(201, response.getStatusCode());
        // Note: Although 201 Created is preferred for POST, this API returns 200
        assertEquals(200, postResponse.getStatusCode()); 


        CreatedBookingResponse createdBooking = postResponse.as(CreatedBookingResponse.class);

        assertNotNull(createdBooking.getBooking());

        // Verify that a bookingid was returned:
        // int bookingId = postResponse.jsonPath().getInt("bookingid");
        int bookingId = createdBooking.getBookingId();
        assertTrue(bookingId > 0, "bookingid should be greater than 0");


        // Verify that the booking was saved:
        Response getResponse = BookingApi.getBookingById(bookingId);
        assertEquals(200, getResponse.getStatusCode());

        Booking fetchedBooking = getResponse.as(Booking.class);

        assertEquals(payload.getFirstname(),       fetchedBooking.getFirstname());
        assertEquals(payload.getLastname(),        fetchedBooking.getLastname());
        assertEquals(payload.getTotalprice(),      fetchedBooking.getTotalprice());
        assertEquals(payload.isDepositpaid(),      fetchedBooking.isDepositpaid());
        assertEquals(payload.getAdditionalneeds(), fetchedBooking.getAdditionalneeds());
        assertEquals(dates.getCheckin(),           fetchedBooking.getBookingdates().getCheckin());
        assertEquals(dates.getCheckout(),          fetchedBooking.getBookingdates().getCheckout());
    }


    @Test
    @Tag("smoke")
    @Tag("regression")
    public void deleteBookingReturns204() {

        BookingDates dates = new BookingDates(
                LocalDate.of( 2027 , 2 , 1 ),
                LocalDate.of( 2027 , 2 , 3 )
        );

        Booking payload = new Booking(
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
        CreatedBookingResponse createdBooking = bookingResponse.as(CreatedBookingResponse.class);
        int bookingId = createdBooking.getBookingId();

        Auth auth = new Auth("admin", "password123");

        Response authResponse = AuthApi.postAuth(auth);
        String authToken = authResponse.then().extract().path("token");

        // For debugging:
        ApiLogger.log("Extracted auth token", authToken);

        Response deleteResponse = BookingApi.deleteBooking(
                bookingId,
                authToken);

        // assertEquals(204, deleteResponse.getStatusCode());
        // DELETE usually returns 204 (No Content)
        // But this API returns 201 on successful DELETE.
        assertEquals(201, deleteResponse.getStatusCode());

        // Verify the booking no longer exists:
        Response getResponse = BookingApi.getBookingById(bookingId);
        assertEquals(404, getResponse.getStatusCode());
    }

}
