package com.codesn.requests;

import com.codesn.payloads.Booking;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookingApi extends BaseApi {

    private static final String apiUrl = baseApiUrl + "booking/";

    public static Response getBookingSummary(){
        return given().get(apiUrl);
    }

    public static Response getBookingById(int id) {
        return given()
                .get(apiUrl + id);
    }

    public static Response postBooking(Booking payload) {
        return given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post(apiUrl);
    }

    public static Response deleteBooking(int id, String tokenValue) {
        return given()
                // .header("Cookie", "token=" + tokenValue)
                .cookie("token", tokenValue)
                .delete(apiUrl + Integer.toString(id));
    }

}
